use rusqlite::Connection;

use crate::{database::Database, types::IdPair};

impl Database {
    pub fn get_all_tags(&self) -> anyhow::Result<Vec<IdPair>> {
        get_all_tags(&self.conn)
    }
    pub fn get_all_active_projects(&self) -> anyhow::Result<Vec<IdPair>> {
        get_all_active_projects(&self.conn)
    }
}

fn get_all_tags(
    conn: &Connection
) -> anyhow::Result<Vec<IdPair>> {
    const GET: &str = include_str!("../../queries/tags/get-all.sql");
    
    let mut stmt = conn.prepare(GET)?;
    let rows = stmt.query_map([], |row| {
        let id: String = row.get(0)?;
        let name: String = row.get(1)?;
        Ok(IdPair{id, name})
    })?;
    
    let mut result: Vec<IdPair> = Vec::new();
    for row in rows {
        let tag = row?;
        result.push(tag);
    };
    Ok(result)
}

fn get_all_active_projects(
    conn: &Connection
) -> anyhow::Result<Vec<IdPair>> {
    const GET: &str = include_str!("../../queries/projects/get-active.sql");

    let mut stmt = conn.prepare(GET)?;
    let rows = stmt.query_map([], |row| {
        let id: String = row.get(0)?;
        let name: String = row.get(1)?;
        Ok(IdPair{id, name})
    })?;

    let mut result: Vec<IdPair> = Vec::new();
    for row in rows {
        let project = row?;
        result.push(project);
    };
    Ok(result)
}
