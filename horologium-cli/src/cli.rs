use std::path::PathBuf;

use clap::{Parser, Subcommand};

use crate::cli::{debug::DebugArgs, display::DisplayArgs, project::ProjectArgs, record::{StartArgs, StopArgs}, tag::TagArgs};

pub mod debug;
pub mod display;
pub mod project;
pub mod record;
pub mod tag;

#[derive(Parser)]
#[command(version)]
#[command(name = "horologium", about = "A time tracker")]
pub struct Cli {
    #[command(subcommand)]
    pub command: Commands,

    #[arg(long, global = true)]
    pub base_path: Option<PathBuf>,

    #[arg(long, global = true)]
    pub db_path: Option<PathBuf>,
}

#[derive(Subcommand)]
pub enum Commands {
    Start(StartArgs),
    Stop(StopArgs),
    Tag(TagArgs),
    Project(ProjectArgs),
    Debug(DebugArgs),
    Display(DisplayArgs),
    Compile,
    Hash,
}
