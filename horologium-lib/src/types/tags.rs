use super::*;
impl CanonicalHash for Tag {
    fn write_canonical(&self, h: &mut blake3::Hasher) {
        h.update(Self::SCHEMA.as_bytes());
        h.update(Self::VERSION.as_bytes());
        self.id.write_canonical(h);
        self.name.write_canonical(h);
        self.color.write_canonical(h);
    }
}
