use super::*;
impl CanonicalHash for Project {
    fn write_canonical(&self, h: &mut blake3::Hasher) {
        h.update(Self::SCHEMA.as_bytes());
        h.update(Self::VERSION.as_bytes());
        self.id.write_canonical(h);
        self.name.write_canonical(h);
        self.color.write_canonical(h);
        self.state.write_canonical(h);
        self.body.write_canonical(h);
    }
}

impl CanonicalHash for ProjectState {
    fn write_canonical(&self, h: &mut blake3::Hasher) {
        match self {
            ProjectState::Active => {
                h.update(&[0]);
            }
            ProjectState::Done { completed_date } => {
                h.update(&[1]);
                completed_date.write_canonical(h);
            }
        }
    }
}
