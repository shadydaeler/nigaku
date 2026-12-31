# Nigaku architecture map

This is a navigation aid for contributors and coding agents. The source code and Gradle configuration are authoritative; this document describes the repository structure visible in the current checkout.

## Application shape

Nigaku is a single Android application assembled from Gradle modules. The `app` module is the composition root and owns most screens, application services, platform activities, and feature flows. Shared domain, persistence, source, and presentation utilities are in separate modules. Anime and manga features often have parallel implementations and separate storage schemas.

```mermaid
flowchart TD
    UI[app: Compose screens, activities, feature flows]
    NAV[core:navigation: routes and navigation scenes]
    DOM[domain: models, repository contracts, interactors]
    DATA[data: repository implementations, SQLDelight]
    SOURCES[source-api and source-local]
    CORE[core modules: archive, common, metro]
    SHARED[presentation-core, presentation-widget, i18n, icons]
    UI --> NAV
    UI --> DOM
    UI --> DATA
    UI --> SOURCES
    UI --> CORE
    UI --> SHARED
    DATA --> DOM
    DATA --> SOURCES
    DOM --> SOURCES
    DOM --> CORE
```

The diagram is a guide, not a complete Gradle dependency graph. Check the relevant `build.gradle.kts` files for exact dependencies.

## Module guide

| Module or path | Responsibility | Useful entry points |
| --- | --- | --- |
| `app/` | Android application, startup, Compose routes/screens, feature UI, platform services, player/reader integration | `app/src/main/java/eu/kanade/tachiyomi/App.kt`; `mihon/app/di/AppGraph.kt`; `mihon/core/navigation/AppNavGraph.kt` |
| `domain/` | Domain models, repository interfaces, interactors, and service contracts | `domain/src/main/java/tachiyomi/domain/` |
| `data/` | SQLDelight databases, handlers, repository implementations, mappers, backup/data services | `data/src/main/java/`; schemas in `data/src/main/sqldelight/` and `data/src/main/sqldelightanime/` |
| `source-api/` | Contracts and shared types used by content sources | `source-api/src/main/` |
| `source-local/` | Local manga/anime source and local media access | `source-local/src/main/` |
| `core:archive` | Archive and EPUB reading/writing | `core/archive/src/main/kotlin/mihon/core/archive/` |
| `core:common` | Shared utilities, feature flags, torrent/common functionality | `core/common/src/main/kotlin/` |
| `core:metro` | Dependency graph access helpers and shared graph utilities | `core/metro/src/main/kotlin/mihon/core/metro/` |
| `core:navigation` | Route types and reusable Navigation 3 scenes/decorators | `core/navigation/src/main/kotlin/mihon/core/navigation/` |
| `presentation-core` | Shared Compose theme, UI components, and presentation utilities | `presentation-core/src/main/java/tachiyomi/presentation/core/` |
| `presentation-widget` | Glance home, lock-screen, and device-specific widgets | `presentation-widget/src/main/java/` |
| `i18n`, `i18n-aniyomi`, `i18n-tail` | Localized resources, including upstream/fork-specific strings | `*/src/commonMain/moko-resources/` |
| `icons/*` | Phosphor UI icons, specialized Material glyphs, and service logos | `icons/phosphor/`; `icons/material-symbols/`; `icons/simple-icons/` |
| `gradle/build-logic` | Convention plugins and build configuration helpers | `gradle/build-logic/src/main/kotlin/` |
| `macrobenchmark/` | Android macrobenchmark configuration and scenarios | `macrobenchmark/README.md` |

## Common request paths

### A screen or navigation change

1. Find the route in `core/navigation/.../AppRoutes.kt` and its screen mapping in `app/.../AppNavGraph.kt`.
2. Find the screen and state holder in `app/src/main/java/`, usually under `eu/kanade/presentation/`, `eu/kanade/tachiyomi/ui/`, or `mihon/feature/`.
3. Trace any state operation into a domain interactor and repository contract.
4. If persistence or source behavior is involved, locate the implementation in `data/` or `source-*` before changing it.

### A database-backed feature

The usual direction is screen/state holder → domain interactor → domain repository interface → data repository implementation → SQLDelight query/handler. Anime and manga databases have separate SQLDelight definitions and migrations. Preserve migration history; do not edit old migrations to represent a new schema change.

### Startup and dependency injection

`App.onCreate()` initializes the Metro graph through `AppGraph` and then starts app-level services and migrations. `core:metro` provides helpers for retrieving that graph. Add bindings at the existing composition boundary rather than constructing long-lived services in screens.

## Anime and manga parity

Anime and manga share some concepts, but their data, source APIs, screens, player/reader flows, and storage are not interchangeable. Before changing a shared-looking feature:

- Search both anime and manga implementations and tests.
- Preserve the intentional differences in models and behavior.
- Update both paths when the requested feature is intended to be shared.
- Verify the correct database and migration set for any persistence change.

## Tests and build conventions

Tests are distributed alongside modules under `src/test/`; app-level tests are under `app/src/test/`. Inspect the module's Gradle tasks and nearby tests to select the narrowest useful check. The root build uses Kotlin DSL, version catalogs in `gradle/*.versions.toml`, and convention plugins in `gradle/build-logic/`.
