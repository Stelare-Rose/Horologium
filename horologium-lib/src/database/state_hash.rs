use anyhow::Context;
use rusqlite::Connection;
use sha2::{Digest, Sha256};

use super::Database;

const HASHED_TABLES: [&str; 3] = ["Projects", "Records", "Tags"];
const STATE_HASH_BYTES: usize = 4;

impl Database {
    pub fn state_hash(&self) -> anyhow::Result<String> {
        state_hash(&self.conn)
    }
}

/// Fingerprint of compiled content, for comparing one device against another.
///
/// Tables are visited in a fixed order and rows within a table are ordered by
/// id, so the digest depends only on content and not on storage order. Each
/// row contributes its id as well as its content hash: the content hash says
/// what a row holds, the id says which rows exist. Clocks are deliberately
/// excluded, since those are per-device and would never agree.
pub fn state_hash(conn: &Connection) -> anyhow::Result<String> {
    let mut hasher = Sha256::new();

    for table in HASHED_TABLES {
        hasher.update(table.as_bytes());

        let query = format!("SELECT id, content_hash FROM {table} ORDER BY id");
        let mut stmt = conn
            .prepare(&query)
            .with_context(|| format!("State Hash | could not prepare query for {table}"))?;
        let mut rows = stmt
            .query([])
            .with_context(|| format!("State Hash | could not read {table}"))?;

        while let Some(row) = rows.next()? {
            let id: String = row.get(0)?;
            let content: Option<Vec<u8>> = row.get(1)?;
            hasher.update(id.as_bytes());
            match content {
                Some(bytes) => hasher.update(&bytes),
                None => hasher.update([0u8]),
            }
        }
    }

    Ok(hasher
        .finalize()
        .iter()
        .take(STATE_HASH_BYTES)
        .map(|byte| format!("{byte:02x}"))
        .collect())
}
