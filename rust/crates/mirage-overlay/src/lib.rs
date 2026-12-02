//! Independent Dynamic Island & Overlay state management (PRD 5.4).

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct OverlayDecision {
    pub should_attach_window: bool,
    pub status_code: &'static str,
}

/// Strictly distinguishes user preference from Android permission state.
pub fn resolve_overlay_lifecycle(user_enabled: bool, has_overlay_permission: bool) -> OverlayDecision {
    if !user_enabled {
        OverlayDecision {
            should_attach_window: false,
            status_code: "STOPPED_BY_USER",
        }
    } else if !has_overlay_permission {
        OverlayDecision {
            should_attach_window: false,
            status_code: "AWAITING_PERMISSION",
        }
    } else {
        OverlayDecision {
            should_attach_window: true,
            status_code: "ACTIVE",
        }
    }
}
