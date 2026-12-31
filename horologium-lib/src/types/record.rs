use super::*;

impl CanonicalHash for Record {
    fn write_canonical(&self, h: &mut blake3::Hasher) {
        h.update(Self::SCHEMA.as_bytes());
        h.update(Self::VERSION.as_bytes());
        self.id.write_canonical(h);
        self.start.write_canonical(h);
        self.body.write_canonical(h);
        self.event.write_canonical(h);
    }
}

impl CanonicalHash for Event {
    fn write_canonical(&self, h: &mut blake3::Hasher) {
        match self {
            Self::Active {
                name,
                tags,
                project,
            } => {
                h.update(&[0]);
                name.write_canonical(h);
                tags.write_canonical(h);
                project.write_canonical(h);
            }
            Self::Inactive { name } => {
                h.update(&[1]);
                name.write_canonical(h);
            }
        }
    }
}
