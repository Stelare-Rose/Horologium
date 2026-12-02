use std::{fs, path::PathBuf};

use anyhow::anyhow;
use chrono::Utc;
use constellation_eridanus::{Eri, serialize};
use nanoid::nanoid;
use sanitize_filename::sanitize;

use crate::{
    types::{Color, Project, ProjectId, ProjectState},
    utils::normalize,
};

use super::Actions;

impl Actions {
    pub fn define_project(
        &self,
        name: String,
        color: Vec<Color>,
        body: Option<String>,
    ) -> anyhow::Result<ProjectId> {
        define_project(&self.base_path, &self.device_id, name, color, body)
    }
    pub fn modify_project(&self, from: &PathBuf, project: Project) -> anyhow::Result<ProjectId> {
        modify_project(&self.base_path, &self.device_id, from, project)
    }
    pub fn complete_project(&self, target: &PathBuf) -> anyhow::Result<ProjectId> {
        complete_project(&self.base_path, &self.device_id, target)
    }
}

fn define_project(
    base_path: &PathBuf,
    device_id: &str,
    name: String,
    color: Vec<Color>,
    body: Option<String>,
) -> anyhow::Result<ProjectId> {
    let id = format!("proj_{}", nanoid!(11));

    let p = Project {
        id: id.clone(),
        name: name.clone(),
        state: ProjectState::Active,
        color,
        body,
    };

    let eri: Eri = p.into();
    let serialized: String = serialize(&eri).map_err(|e: String| anyhow!(e))?;

    // File Write - Clock first
    let path = base_path.join("Projects");
    fs::create_dir_all(&path)?;

    let sanitized_device = sanitize(device_id);
    let clock_path = path.join(format!("{sanitized_device}.clock"));
    let current: u64 = fs::read_to_string(&clock_path)
        .ok()
        .and_then(|s| s.trim().parse().ok())
        .unwrap_or(0);

    fs::write(clock_path, (current + 1).to_string())?;

    let sanitized = sanitize(&name);
    let file_path = path.join(format!("{sanitized}-{id}-{sanitized_device}.eri"));

    fs::write(&file_path, serialized)?;

    Ok(ProjectId { id, name })
}

fn modify_project(
    base_path: &PathBuf,
    device_id: &str,
    from: &PathBuf,
    project: Project,
) -> anyhow::Result<ProjectId> {
    let from = normalize(base_path, from)?;
    let path = &base_path.join("Projects");
    fs::create_dir_all(&path)?;

    let sanitized = sanitize(&project.name);

    let sanitized_device = sanitize(device_id);
    let id = project.id.clone();
    let name = project.name.clone();

    let e: Eri = project.into();
    let serialized = serialize(&e).map_err(|e: String| anyhow!(e))?;

    let file_path = path.join(format!("{sanitized}-{id}-{sanitized_device}.eri"));
    let clock_path = path.join(format!("{sanitized_device}.clock"));
    let current: u64 = fs::read_to_string(&clock_path)
        .ok()
        .and_then(|s| s.trim().parse().ok())
        .unwrap_or(0);

    fs::write(clock_path, (current + 1).to_string())?;

    fs::write(&file_path, serialized)?;

    if file_path != from {
        fs::remove_file(from)?;
    };

    Ok(ProjectId { id, name })
}

fn complete_project(
    base_path: &PathBuf,
    device_id: &str,
    target: &PathBuf,
) -> anyhow::Result<ProjectId> {
    let target = normalize(base_path, target)?;
    let path = base_path.join("Projects");
    fs::create_dir_all(&path)?;

    let contents = fs::read_to_string(&target)?;
    let eri = constellation_eridanus::parse(&contents).map_err(|e: String| anyhow!(e))?;
    let mut project: Project = eri.try_into()?;
    let now = Utc::now().date_naive();
    let id = project.id.clone();
    let name = project.name.clone();
    let sanitized = sanitize(&project.name);

    project.state = ProjectState::Done {
        completed_date: now,
    };

    let e: Eri = project.into();
    let serialized = serialize(&e).map_err(|e: String| anyhow!(e))?;

    let sanitized_device = sanitize(device_id);
    let clock_path = path.join(format!("{sanitized_device}.clock"));
    let current: u64 = fs::read_to_string(&clock_path)
        .ok()
        .and_then(|s| s.trim().parse().ok())
        .unwrap_or(0);
    fs::write(clock_path, (current + 1).to_string())?;
    let file_path = path.join(format!("{sanitized}-{id}-{sanitized_device}.eri"));

    fs::write(&file_path, serialized)?;
    if file_path != *target {
        fs::remove_file(target)?;
    };

    Ok(ProjectId { id, name })
}
