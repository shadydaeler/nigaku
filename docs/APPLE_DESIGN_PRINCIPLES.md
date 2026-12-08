# Nigaku design direction: Apple-inspired, Android-native

This document translates the repository's Apple design reference into durable product principles for Nigaku. It guides visual and interaction work; it does not claim the planned redesign has been implemented.

The detailed screen inventory, proposals, and migration slices are in [`APPLE_DESIGN_UI_MIGRATION_PLAN.md`](APPLE_DESIGN_UI_MIGRATION_PLAN.md). The interaction reference is [`.agents/skills/apple-design/SKILL.md`](../.agents/skills/apple-design/SKILL.md). Verify proposed APIs, dependencies, metrics, and file paths against the current Android project before implementation.

## Product character

Nigaku is a media companion for anime and manga. Artwork and reading/watching content should carry the visual weight; controls should be clear, quiet, and easy to reach. The product may draw on Apple's care for hierarchy, typography, materials, and motion while still feeling like a deliberate Android app.

Design should support the app's real use: browsing large libraries, resuming an episode or chapter, reading for long periods, controlling playback, and managing downloaded media. Preserve power-user controls and customization instead of simplifying them away for visual neatness.

## Principles

### 1. Make content the focus

Use artwork, episode/chapter information, and progress to establish hierarchy. Keep persistent controls compact and make secondary actions discoverable without obscuring content. Decorative treatments must serve focus, grouping, or feedback.

### 2. Respond to input immediately

Show touch feedback at press and keep drag-driven surfaces attached to the gesture. Use interruptible Compose animation for interactions that can be redirected. Hand gesture velocity into settling motion when it improves the sense of control. Avoid animation that delays a useful action.

### 3. Use motion to explain state

Motion should show where content came from, what changed, and where it went. Keep enter and exit paths spatially consistent. Use restrained settling by default; reserve overshoot for interactions with clear user momentum. Respect Android's predictive back and system gesture ownership.

### 4. Give surfaces a clear hierarchy

Use calm, readable content surfaces and reserve translucency for controls that float over moving or changing content. Blur is optional and must have a legible fallback. Do not stack translucent layers when that reduces contrast. Consider image-heavy backgrounds, playback video, low-end devices, and battery use.

### 5. Design for reading and viewing comfort

Use legible type, comfortable line spacing, and adaptable text sizing. Ensure controls remain readable over artwork and video. Keep player chrome unobtrusive when idle but easy to summon, and keep reader controls predictable and configurable.

### 6. Keep Android platform behavior first-class

Use Android system back, edge-to-edge and window insets, haptics, accessibility APIs, and adaptive layouts appropriately. Do not imitate iOS navigation in a way that conflicts with Android gesture navigation or device conventions. Avoid Apple-only assets such as SF Symbols; use the repository's icon system or original assets.

### 7. Make accessibility part of the design

Preserve touch target sizes, semantics, focus order, contrast, and large font support. Support reduced motion and transparency when introducing motion or glass-like surfaces. Never encode meaning through color or animation alone. Check empty, loading, error, and content states.

### 8. Preserve Nigaku's identity

Apple is a reference for craft, not a template to copy screen-for-screen. Keep choices tied to Nigaku's media workflows, anime/manga parity, and established user preferences. Avoid applying glass, pills, gradients, or spring motion by default when a simpler treatment communicates better.

## Native implementation notes

- Implement with Jetpack Compose and the Android APIs already used in the relevant area. The skill's CSS, DOM, Pointer Events, browser backdrop filters, and web animation examples are conceptual references only.
- Prefer Compose primitives such as `Animatable`, `SpringSpec`, gesture detectors, nested scrolling, and semantics where they fit the interaction and repository patterns.
- Check actual API levels, `SurfaceView`/MPV behavior, device capability, and existing preference state before choosing blur, shaders, haptics, or other effects.
- Respect existing theme modes, custom colors, Monet/dynamic color, pure black mode, and cover-based themes unless the user explicitly asks to change theme behavior.
- Prefer reusable components only after the interaction is clear and a second real use case exists. Keep prototypes and one-off screen composition local until a pattern proves useful.

## Design review questions

Before calling a UI slice ready, check:

- What user goal does each prominent visual treatment support?
- Does the interface remain understandable without motion, blur, or color cues?
- Does touch feedback begin immediately, and can the user interrupt motion?
- Do back, dismissal, and re-entry behave consistently with Android?
- Does it work at large font scales, in dark/light themes, and on relevant phone/tablet sizes?
- Are existing actions and preferences still available?
- Has the result been reviewed in the real screen context, not only a component preview?
