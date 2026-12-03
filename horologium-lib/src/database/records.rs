use std::path::PathBuf;

use anyhow::Context;
use rusqlite::{Connection, OptionalExtension, params, types::Null};

use crate::{
    types::{Event, Record},
    utils::hash_of,
};

use super::Database;

impl Database {
    pub fn upsert_record(&self, record: Record, path: &PathBuf, fp: u64) -> anyhow::Result<()> {
        upsert_record(&self.conn, record, path, fp)
    }
    pub fn remove_record(&self, path: &PathBuf) -> anyhow::Result<()> {
        remove_record(&self.conn, path)
    }
}

pub fn upsert_record(
    conn: &Connection,
    record: Record,
    path: &PathBuf,
    fp: u64,
) -> anyhow::Result<()> {
    const UPDATE_NEXT: &str = include_str!("../../queries/records/upsert-next.sql");
    const UPDATE_PREV: &str = include_str!("../../queries/records/upsert-prev.sql");
    const UPSERT_RECORD: &str = include_str!("../../queries/records/upsert.sql");
    const INSERT_RECORD_TAG: &str = include_str!("../../queries/records/insert-tags.sql");
    const CLEAN_TAG: &str = include_str!("../../queries/records/clean-tags.sql");

    // We always try to remove record here, see Issue #1
    remove_record(conn, path)?;

    let record_id = &record.id.0;
    let start_epoch = record.start.timestamp_millis();
    let hash = hash_of(&record);

    match record.event {
        Event::Active {
            name,
            tags,
            project,
        } => {
            let project_id = project.map(|p| p.id);
            conn.prepare_cached(UPSERT_RECORD)?
                .execute(params![
                    record_id,
                    name,
                    "active",
                    start_epoch,
                    project_id,
                    path.to_str(),
                    fp as i64,
                    hash.as_slice()
                ])
                .with_context(|| {
                    format!(
                        "Database Record Upsert | Failed Upsert of Record {:?}",
                        name
                    )
                })?;
            conn.prepare_cached(CLEAN_TAG)?
                .execute(params![record_id])?;
            let mut stmt = conn.prepare(INSERT_RECORD_TAG)?;
            for (i, tag) in tags.iter().enumerate() {
                stmt.execute(params![
                    tag.id,
                    record_id,
                    i as i64,
                ]).with_context(|| format!("Database Record Upsert | Failed Tag Upsert of Record {:?}, with tag {:?}", name, tag.name))?;
            }
        }
        Event::Inactive { name } => {
            conn.prepare_cached(UPSERT_RECORD)?
                .execute(params![
                    record_id,
                    name,
                    "inactive",
                    start_epoch,
                    Null,
                    path.to_str(),
                    fp as i64,
                    hash.as_slice()
                ])
                .with_context(|| {
                    format!(
                        "Database Record Upsert | Failed Upsert of Record {:?}",
                        name
                    )
                })?;
        }
    };

    // Update adjacent records
    conn.prepare_cached(UPDATE_PREV)?
        .execute(params![start_epoch, record_id])
        .with_context(|| {
            format!(
                "Database Record Upsert | Failed Previous update of Record {:?}",
                record_id
            )
        })?;
    conn.prepare_cached(UPDATE_NEXT)?
        .execute(params![start_epoch, record_id])
        .with_context(|| {
            format!(
                "Database Record Upsert | Failed Next update of Record {:?}",
                record_id
            )
        })?;
    Ok(())
}

pub fn remove_record(conn: &Connection, path: &PathBuf) -> anyhow::Result<()> {
    const CLEAN_TAGS: &str = include_str!("../../queries/records/clean-tags.sql");
    const GET_START_AND_ID: &str = include_str!("../../queries/records/get-start-and-id.sql");
    const DELETE_STITCH: &str = include_str!("../../queries/records/delete-stitch.sql");
    const DELETE_RECORD: &str = include_str!("../../queries/records/delete.sql");

    let Some((id, start)): Option<(String, i64)> = conn
        .query_row(GET_START_AND_ID, params![path.to_str()], |row| {
            let id: String = row.get(0)?;
            let start: i64 = row.get(1)?;
            Ok((id, start))
        })
        .optional()?
    else {
        return Ok(()); // this is a valid outcome.
    };

    conn.prepare_cached(DELETE_STITCH)?
        .execute(params![start, id])?;
    conn.prepare_cached(CLEAN_TAGS)?.execute(params![id])?;
    conn.prepare_cached(DELETE_RECORD)?
        .execute(params![path.to_str()])?;
    Ok(())
}
