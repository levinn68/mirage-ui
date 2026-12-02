//! Declarative theme & style ID validation (zero arbitrary code execution).

pub fn is_valid_style_id(id: &str) -> bool {
    !id.is_empty()
        && id.len() <= 64
        && id
            .bytes()
            .all(|b| b.is_ascii_lowercase() || b.is_ascii_digit() || b == b'-')
        && !id.starts_with('-')
        && !id.ends_with('-')
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn validates_canonical_ids() {
        assert!(is_valid_style_id("obsidian-glass"));
        assert!(is_valid_style_id("liquid-glass"));
        assert!(!is_valid_style_id("BAD ID"));
        assert!(!is_valid_style_id("-leading"));
        assert!(!is_valid_style_id(""));
    }
}
