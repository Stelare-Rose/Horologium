use std::{collections::HashMap, fs, path::PathBuf};

use anyhow::anyhow;
use chrono::NaiveDate;
use rayon::prelude::*;

use crate::{
    compile::{
        Compile,
        utils::{FileAction, compare_fingerprints, count_clocks},
    },
    database::{Database, delete_clock, remove_record, upsert_clock, upsert_record},
    types::Record,
    utils::{event_path, fingerprint},
};

impl Compile {
    pub fn compile_all_records(&mut self) -> anyhow::Result<()> {
        compile_all_records(&self.base_path, &mut self.database)
    }
    pub fn compile_day_records(&mut self, day: &NaiveDate) -> anyhow::Result<()> {
        compile_day_records(&self.base_path, &mut self.database, day)
    }
}

fn compile_all_records(base_path: &PathBuf, database: &mut Database) -> anyhow::Result<()> {
    let mut clocks = database.get_all_record_clocks()?;
    let mut all_actions: Vec<FileAction> = Vec::new();

    let records_root = base_path.join("Records");
    if !records_root.is_dir() {
        // Any remaining clocks are from directories that don't exist, clean up db
        for c in clocks.into_keys() {
            let mut delete_actions = compile_records(database, &c)?;
            all_actions.append(&mut delete_actions);
            all_actions.push(FileAction::ClockDelete { path: c });
        }
        process_records(all_actions, database)?;
        return Ok(());
    }

    // Collect day folders
    let mut days: Vec<PathBuf> = Vec::new();
    for year_entry in fs::read_dir(&records_root)? {
        let year_path = year_entry?.path();
        if !year_path.is_dir() {
            continue;
        }

        for month_entry in fs::read_dir(&year_path)? {
            let month_path = month_entry?.path();
            if !month_path.is_dir() {
                continue;
            }

            for day_entry in fs::read_dir(&month_path)? {
                let day_path = day_entry?.path();
                if day_path.is_dir() {
                    days.push(day_path);
                }
            }
        }
    }

    // Count clocks in parallel
    const THREADS: usize = 4;
    let pool = rayon::ThreadPoolBuilder::new()
        .num_threads(THREADS)
        .build()?;

    let sums = pool.install(|| {
        days.into_par_iter()
            .map(|day| {
                let sum = count_clocks(&day)?;
                Ok((day, sum))
            })
            .collect::<anyhow::Result<Vec<(PathBuf, u64)>>>()
    })?;

    // Compare on one thread
    for (day_path, clock_sum) in sums {
        if clocks.remove(&day_path) == Some(clock_sum) {
            continue;
        }

        all_actions.append(&mut compile_records(database, &day_path)?);
        all_actions.push(FileAction::ClockUpsert {
            path: day_path,
            clock: clock_sum,
        });
    }

    // Any remaining clocks are from directories that don't exist, clean up db
    for c in clocks.into_keys() {
        let mut delete_actions = compile_records(database, &c)?;
        all_actions.append(&mut delete_actions);
        all_actions.push(FileAction::ClockDelete { path: c });
    }

    process_records(all_actions, database)?;
    Ok(())
}

fn compile_day_records(
    base_path: &PathBuf,
    database: &mut Database,
    day: &NaiveDate,
) -> anyhow::Result<()> {
    let path = event_path(base_path, day);
    let mut actions: Vec<FileAction> = Vec::new();

    if !path.is_dir() {
        // directory doesn't exist, clean up its clock and corresponding directory
        actions.append(&mut compile_records(database, &path)?);
        actions.push(FileAction::ClockDelete { path: path.clone() });
        process_records(actions, database)?;
        Ok(())
    } else {
        let cached_clock = database.get_record_clock(&path)?;
        let clock = count_clocks(&path)?;

        if clock != cached_clock {
            actions.append(&mut compile_records(database, &path)?);
            actions.push(FileAction::ClockUpsert { path: path, clock });
            process_records(actions, database)?;
        }
        Ok(())
    }
}

fn compile_records(database: &mut Database, path: &PathBuf) -> anyhow::Result<Vec<FileAction>> {
    let mut fingerprints: HashMap<PathBuf, u64> = HashMap::new();
    // If not directory, fall through and let all fingerprints go to delete
    if path.is_dir() {
        for entry in fs::read_dir(&path)? {
            let entry = entry?;
            let path = entry.path();
            if path.extension().and_then(|e| e.to_str()) != Some("eri") {
                continue;
            }
            let fp = fingerprint(&path)?;
            fingerprints.insert(path, fp);
        }
    }
    let cache_fingerprints: HashMap<PathBuf, u64> = database.get_record_fingerprints(&path)?;
    let actions = compare_fingerprints(fingerprints, cache_fingerprints);
    Ok(actions)
}

fn process_records(actions: Vec<FileAction>, database: &mut Database) -> anyhow::Result<()> {
    const THREADS: usize = 4;

    // Nothing to do, so skip the pool and transaction
    if actions.is_empty() {
        return Ok(());
    }

    let pool = rayon::ThreadPoolBuilder::new()
        .num_threads(THREADS)
        .build()?;

    // Read and parse every upsert in parallel (order is preserved)
    let records = pool.install(|| {
        actions
            .par_iter()
            .filter_map(|action| match action {
                FileAction::Upsert { path, .. } => Some(path),
                _ => None,
            })
            .map(|path| {
                let raw = fs::read_to_string(path)?;
                let record: Record = constellation_eridanus::parse(&raw)
                    .map_err(|s: String| anyhow!(s))?
                    .try_into()?;
                Ok(record)
            })
            .collect::<anyhow::Result<Vec<Record>>>()
    })?;
    let mut records = records.into_iter();

    // Write on one thread
    let tx = database.new_transaction()?;
    for item in actions {
        match item {
            FileAction::Upsert { path, fingerprint } => {
                let record = records
                    .next()
                    .ok_or_else(|| anyhow!("missing parsed record"))?;
                upsert_record(&tx, record, &path, fingerprint)?;
            }
            FileAction::Delete { path } => {
                remove_record(&tx, &path)?;
            }
            FileAction::ClockUpsert { path, clock } => {
                upsert_clock(&tx, &path, clock)?;
            }
            FileAction::ClockDelete { path } => {
                delete_clock(&tx, &path)?;
            }
        }
    }
    tx.commit()?;
    Ok(())
}
