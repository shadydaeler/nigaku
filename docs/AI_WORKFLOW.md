# AI-assisted contribution workflow

This document describes how an AI coding agent should take a Nigaku task from request to a reviewable handoff. It applies to code, documentation, and design work. User instructions and higher-priority environment rules take precedence.

## 1. Understand the request

- Identify the requested outcome, affected user flow, likely modules, and constraints.
- Read the repository instructions and the relevant architecture/design docs. Search the code for current implementations and tests before proposing a change.
- Separate verified facts from assumptions. Continue independent work when a clarification is optional; ask when a missing decision blocks a safe or coherent result.
- For broad changes, outline a few small milestones and keep each change understandable on its own.

## 2. Plan the change

- Trace UI changes from route/screen to state holder, domain contract, and data implementation as needed. Prefer changing the narrowest layer that owns the behavior.
- List behavior that must remain intact: anime/manga parity, state transitions, navigation/back, persistence, accessibility, and relevant player/reader/source integrations.
- Check the Apple design migration plan against actual files and APIs. Record discrepancies rather than silently treating proposed details as current facts.
- The migration plan labels five strategic design choices “Confirm Before Coding.” Do not silently treat its recommended defaults as approved. For work that depends on one of those choices, present the concrete tradeoff and ask the user; continue independent work that does not depend on it.
- Choose an implementation that fits the existing architecture. State design decisions when more than one reasonable approach would change the experience.

## 3. Coordinate work

- Use delegated work only when available and permitted by the active instructions. Delegate bounded research or independent modules; avoid parallel edits to shared files.
- Give each delegate the task context, relevant file paths, expected output, and constraints. The coordinating agent owns integration, conflict resolution, and the final review.
- Keep a concise progress update for work that spans multiple steps. Do not use a task plan for a small, self-contained edit.

## 4. Implement

- Follow existing naming, package, state, and UI patterns unless the request calls for a deliberate change.
- Avoid unrelated cleanup, speculative abstraction, and new dependencies without a clear need.
- For UI work, apply `docs/APPLE_DESIGN_PRINCIPLES.md`, using `.agents/skills/apple-design/SKILL.md` as supporting design reference. Translate principles into native Compose/Android interactions; do not transplant web examples literally.
- Preserve feature behavior while updating presentation. Update both anime and manga variants where the feature is shared or the app already maintains parity.
- Update documentation when implementation changes invalidate a durable architecture or workflow statement. Keep the large migration plan aligned when completing a planned migration slice.

## 5. Verify proportionally

Select checks based on the changed code and task instructions. Examples:

| Change | Useful verification |
| --- | --- |
| Domain or data logic | Focused unit tests; relevant module compile |
| SQLDelight schema or migration | Migration tests and database generation/compile |
| Compose screen or interaction | Relevant compile/tests, then emulator/device review when available |
| Navigation, player, or reader behavior | Compile plus focused flow checks on affected device configurations |
| Documentation only | Check links, paths, headings, and consistency with the repository |

Do not claim a check passed unless it ran and completed. Report any check that was skipped, failed, or blocked, with enough detail for the next person to act. A compile does not replace interaction verification for gesture-driven UI.

## 6. Review before handoff

- Inspect the final diff for accidental edits, stale comments, unrelated formatting, and missing files.
- Check whether changes preserve the requested scope and stated invariants.
- Summarize the outcome, key files, verification performed, and remaining risks or follow-up work. Keep the summary factual and concise.

## Documentation map

- [`../AGENTS.md`](../AGENTS.md): repository-wide agent rules and invariants.
- [`ARCHITECTURE.md`](ARCHITECTURE.md): current module and request-flow map.
- [`APPLE_DESIGN_PRINCIPLES.md`](APPLE_DESIGN_PRINCIPLES.md): Nigaku's native Apple-inspired design direction.
- [`APPLE_DESIGN_UI_MIGRATION_PLAN.md`](APPLE_DESIGN_UI_MIGRATION_PLAN.md): detailed proposed migration plan and parity checklist.
