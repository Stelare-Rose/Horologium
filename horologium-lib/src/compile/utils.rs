use std::{
    collections::HashMap,
    fs::{self, File},
    io::Read,
    path::PathBuf,
    time::UNIX_EPOCH,
};

use anyhow::anyhow;
use blake3::Hasher;

use crate::compile::Compile;

pub enum FileAction {
    Upsert { path: PathBuf, fingerprint: u64 },
    Delete { path: PathBuf },
    ClockUpsert { path: PathBuf, clock: u64 },
    ClockDelete { path: PathBuf },
}

pub fn compare_fingerprints(
    fp: HashMap<PathBuf, u64>,
    mut c_fp: HashMap<PathBuf, u64>,
) -> Vec<FileAction> {
    let mut actions: Vec<FileAction> = Vec::new();
    for (path, fp) in fp {
        match c_fp.remove(&path) {
            Some(cache_fp) if cache_fp != fp => {
                actions.push(FileAction::Upsert {
                    path,
                    fingerprint: fp,
                });
            }
            Some(_) => {
                // fingerprints are the same, we skip it here
            }
            None => {
                actions.push(FileAction::Upsert {
                    path,
                    fingerprint: fp,
                });
            }
        }
    }

    // Anything remaining in cache_fingerprints are deletes.
    for path in c_fp.into_keys() {
        actions.push(FileAction::Delete { path });
    }
    actions
}

pub fn count_clocks(path: &PathBuf) -> anyhow::Result<u64> {
    if !path.is_dir() {
        return Err(anyhow!("Path is not a directory"));
    }

    let mut sum: u64 = 0;
    let mut buf = String::new();
    let mut count: u64 = 0;

    for entry in fs::read_dir(path)? {
        let entry = entry?;
        count += 1;

        if !entry.file_type()?.is_file() {
            continue;
        }

        let file_path = entry.path();
        if file_path.extension().and_then(|e| e.to_str()) == Some("clock") {
            sum += read_clock(&file_path, &mut buf).unwrap_or(0);
        }
    }

    let mut hasher = Hasher::new();
    hasher.update(&sum.to_le_bytes());
    hasher.update(&count.to_le_bytes());
    hasher.update(
        &fs::metadata(path)?
            .modified()?
            .duration_since(UNIX_EPOCH)?
            .as_nanos()
            .to_le_bytes(),
    );
    let hash = hasher.finalize();
    let bytes: [u8; 8] = hash.as_bytes()[..8].try_into().unwrap();
    Ok(u64::from_le_bytes(bytes))
}

fn read_clock(path: &PathBuf, buf: &mut String) -> Option<u64> {
    buf.clear();
    let mut file = File::open(path).ok()?;
    file.read_to_string(buf).ok()?;
    buf.trim().parse().ok()
}

pub fn delete_path_from_any_table(compile: &Compile, path: &PathBuf) -> anyhow::Result<()> {
    let path_str = path.to_str().ok_or_else(|| anyhow!("non-utf8 path"))?;

    if path_str.contains("/Records/") {
        compile.database.remove_record(path)?;
    } else if path_str.contains("/Projects/") {
        compile.database.remove_project(path)?;
    } else if path_str.contains("/Tags/") {
        compile.database.remove_tag(path)?;
    } else {
        return Err(anyhow!(
            "Could not determine record type from path: {path_str}"
        ));
    }

    Ok(())
}
