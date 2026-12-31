# Apple Design UI/UX Migration Plan — Animetail (`nigaku`)

> **Goal:** Rebuild the entire UI/UX of Animetail from the ground up with an **Apple Design mindset** — combining **WWDC Fluid Interfaces** (interruptible springs, velocity handoff, momentum projection, rubber-banding, zero-latency touch response), **Apple HIG / Liquid Glass** (strict control-layer translucency vs. calm content surfaces, optical typography, depth hierarchy), and **Apple TV / Apple Books** media ergonomics — while keeping **100% feature parity** across every Mihon, Aniyomi, Animetail, SY, and KMK capability.

---

## 1. Architectural Strategy & Hard Boundary

The codebase is already cleanly layered around **AndroidX Navigation 3**, **Metro DI**, **Jetpack Compose (BOM 2026.11.01)**, and a centralized **`presentation-core`** module. We exploit that boundary so the redesign feels like a brand-new app without risking data corruption or business-logic regressions:

```mermaid
flowchart LR
    subgraph Touch["Redesign Scope (UI / Presentation Only)"]
        PC["presentation-core\n(Motion, Glass, Type, Tokens, Primitives)"]
        NAV["core/navigation\n(Parallax Nav3, Stacked Sheets, Split View)"]
        PRES["app/.../presentation & ui\n(Screens, HUDs, Dialogs, 6 XML -> Compose)"]
        WID["presentation-widget\n(Glance Widgets)"]
    end

    subgraph Frozen["Untouched Core (100% Behavior Preserved)"]
        DOM["domain & ViewModels/ScreenModels"]
        DAT["data (SQLDelight, Backup, Sync, Cast, Downloads)"]
        ENG["Engines (MPV, WebGPU, Pager, Webtoon, Sources, Trackers)"]
    end

    Touch --> Frozen
```

- **Untouched:** `domain/`, `data/`, `source-api/`, `source-local/`, `core:archive`, `core:common`, `core:metro`, database schemas, preference keys, backup schemas, and ViewModel/ScreenModel state contracts.
- **Rebuilt:** `presentation-core/`, `core/navigation/` scenes & transitions, `app/src/main/java/eu/kanade/presentation/`, Compose UI layers inside `app/src/main/java/eu/kanade/tachiyomi/ui/` & `mihon/feature/`, `presentation-widget/`, and the **6 remaining XML layouts** (`edit_anime_dialog.xml`, `edit_manga_dialog.xml`, `discord_login_activity.xml`, `dialog_stub_textinput.xml`, `pref_widget_switch_material.xml`; `player_layout.xml` keeps only the native `AniyomiMPVView` surface host).

---

## 2. Five Strategic Decisions & Tradeoffs

> [!IMPORTANT]
> Confirm proposed choices before coding. Decision 5 records the agreed icon family and weight.

1. **Theme Strategy — Keep all 21 `AppTheme`s + `CoverBasedTheme`, recast as Apple Neutral-Surface + Vibrant-Accent:**
   - *Tension:* Material 3 Expressive washes entire surfaces in tinted pastels; Apple Design keeps canvases neutral (`#F2F2F7` / `#FFFFFF` in Light; `#000000` / `#1C1C1E` in Dark/OLED) and reserves color for the **accent tint**, artwork, and subtle atmospheric glow behind heroes.
   - *Recommendation:* Preserve every theme enum (`AppTheme`, `MONET`, `CUSTOM` color picker, `CoverBasedTheme`, `themeDarkAmoled`), but map each theme to an **Apple Surface System** (neutral grouped backgrounds + theme-derived primary accent tint + subtle radial hero ambient glow on Detail screens). Users keep all 21 themes without breaking the Apple aesthetic.
2. **Top-Level Navigation — Floating Liquid Glass Tab Bar (max 5 slots) + Detached Search Orb:**
   - *Tension:* Animetail supports up to 7 `TopLevelRoute`s (`Home`, `AnimeLibrary`, `MangaLibrary`, `Updates`, `History`, `Browse`, `More`), whereas Apple HIG caps bottom tabs at 5 and puts Search in a detached floating circular button (iOS 26 style) or top pill.
   - *Recommendation:* Default to a **floating translucent glass pill tab bar** that gracefully minimizes on scroll (`Home`/`Library`, `Updates`, `Browse`, `More` + optional detached circular **Search** orb triggering global/library search), while keeping 100% parity with `NavStyle`, `showHomeTab`, `showNavUpdates`, `showNavHistory`, `bottomBarLabels`, and all tab reselect/long-press shortcuts. On tablets (`isTabletUi()`), replace `NavigationRail` with a translucent **iPadOS floating Sidebar** with collapsible width.
3. **Android Predictive Back vs. iOS Edge-Swipe Back:**
   - *Tension:* On Android 14–16 (`targetSdk = 36`), left-edge swipe is owned by the OS for Predictive Back. Adding a custom Compose drag detector fights the OS.
   - *Recommendation:* Wire Apple's exact **iOS push/pop parallax** (foreground translates `0 → 100%`, background translates `-28% → 0%` with a subtle dimming veil) directly into Navigation 3's `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec` in [MainActivity.kt](../app/src/main/java/eu/kanade/tachiyomi/ui/main/MainActivity.kt#L374-L382). Android's system back swipe becomes a 1:1 interruptible iOS swipe-back automatically.
4. **Backdrop Blur & MPV `SurfaceView` Constraint (`minSdk = 26`):**
   - *Tension:* Compose backdrop blur libraries (`dev.chrisbanes.haze`) use `GraphicsLayer` + `RenderEffect` (API 31+) and AGSL `RuntimeShader` (API 33+), and **cannot capture pixels behind an Android `SurfaceView`** (used by `AniyomiMPVView` for zero-copy hardware video decoding). Switching MPV to `TextureView` would hurt 4K/HDR playback and battery life.
   - *Recommendation:* Add **`dev.chrisbanes.haze`** (single lightweight dependency) for real-time backdrop blur across the entire app shell with **3 automatic hardware tiers** (API 33+ blur + specular AGSL edge sheen → API 31–32 `RenderEffect` frosted blur → API 26–30 / Low-RAM / Reduce-Transparency tinted translucent surface). Inside `PlayerActivity`, keep MPV on `SurfaceView` and render the Apple TV HUD capsules with a **dark smoked-glass material** (high-contrast semi-opaque charcoal fill + luminous specular rim + subtle inner shadow), reserving live blur for full-screen Compose sheets.
5. **In-app iconography — Phosphor Regular (confirmed)**
   - Use **Phosphor Regular** for buttons, menus, unselected sidebar tabs, reader and player controls, and secondary icons. Keep Regular at compact sizes. Preserve launcher artwork, brand and service logos, and controls supplied by platform SDKs.
   - **State treatment:** Use Phosphor Fill for all bottom navigation tabs in both states, for selected sidebar tabs, for active toggles where the silhouette communicates state, and for the primary Play action. Keep selection indicators and accessibility semantics even when the two glyphs look alike.

### In-app icon migration

The [Phosphor module](../icons/phosphor/build.gradle.kts) generates Compose vectors from selected SVGs with Valkyrie. Specialized controls retain their existing symbols where Phosphor lacks an equivalent, including numbered seek actions and orientation locks. [HomeScreen.kt](../app/src/main/java/eu/kanade/tachiyomi/ui/home/HomeScreen.kt) already switches between Regular and Fill icons for the floating bar and sidebar. Preserve its selection animation, reduced-motion behavior, badges, labels, and long-press actions.

1. Inventory icons by action and state. Import the required [Phosphor SVGs](https://github.com/phosphor-icons/core) with their license and use the existing [Valkyrie generation pattern](../icons/phosphor/build.gradle.kts). Identify directional icons that need RTL mirroring.
2. Start with shared app bars and Home controls. Review Regular at the existing sizes, including 24 dp app bar actions, 20 dp glass buttons, and the 18 dp Watch now icon. Keep glyph size independent of the touch target.
3. Migrate all seven destinations together across the phone bar and tablet sidebar. Review the 22 dp floating tab icons in both states, including configurations with hidden labels.
4. Migrate library, details, browse, updates, history, settings, reader, player, and Cast controls in small groups. Check equivalent anime and manga actions together. Retain specialized artwork where a generic symbol would obscure the action.
5. Check light and dark themes, contrast over artwork and video, large text, RTL, TalkBack labels and selected states, and touch targets. Remove superseded resources only after checking remaining Kotlin and XML references.

---

## 3. The Apple Design System Foundation (`presentation-core`)

Every principle from [.agents/skills/apple-design/SKILL.md](../.agents/skills/apple-design/SKILL.md) maps to a concrete primitive in `presentation-core/src/main/java/tachiyomi/presentation/core/apple/`:

### 3.1 Physics & Motion Engine (`AppleMotion.kt`)

Translates WWDC *Designing Fluid Interfaces* directly into Jetpack Compose `androidx.compose.animation.core`:

| Principle (`SKILL.md`) | Compose Implementation | Concrete Parameters |
|---|---|---|
| **§4 Springs (`response`, `damping`)** | `fun <T> appleSpring(response: Float, damping: Float): SpringSpec<T>` using `stiffness = (2π / response)²` | **Default UI:** `damping = 1.0f, response = 0.35f` (`k ≈ 322f`)<br>**Move / PiP / CastBubble:** `damping = 1.0f, response = 0.40f` (`k ≈ 247f`)<br>**Sheet / Drawer / Flick:** `damping = 0.80f, response = 0.30f` (`k ≈ 439f`)<br>**Rotation:** `damping = 0.80f, response = 0.40f` |
| **§1 Zero-Latency Press** | `Modifier.applePressable(scale = 0.96f)` reacting on `PressInteraction.Press` (pointer-down, not click) with instant `100ms` scale-down + spring release; disables M3 ripple halo on cards/buttons | Cards `0.97f`, Pills/Buttons `0.94f`, Hero CTA `0.96f`, Tab items `0.90f` |
| **§2 Direct 1:1 Manipulation & §3 Interruptibility** | `Animatable` + `pointerInput` with `VelocityTracker`, always starting from live `animatable.value`; independent X & Y `Animatable`s for 2D draggable surfaces (`CastBubble`, cover lightbox) | Zero input lockout during transitions; re-targeting carries live velocity |
| **§5 Velocity Handoff & §6 Momentum Projection** | `fun project(velocityPxPerSec: Float, decelRate: Float = 0.998f): Float = (velocityPxPerSec / 1000f) * decelRate / (1f - decelRate)` | Snap target chosen from `currentPos + project(releaseVelocity)`, then `animatable.animateTo(target, appleSpring(...), initialVelocity = releaseVelocity)` |
| **§9 Rubber-Banding** | `fun rubberband(overshoot: Float, dim: Float, c: Float = 0.55f): Float = (overshoot * dim * c) / (dim + c * abs(overshoot))` | Applied to sheets dragged past open detent, lightbox drag/pinch limits, swipe-row overswipe, and custom scroll edges |
| **§7 Spatial Consistency & §8 Direction Hinting** | `SharedTransitionLayout` at `MainActivity` root + `TransformOrigin` anchored to trigger bounds for menus/popovers | Enter/exit always symmetric; menus materialize from trigger corner (`scale 0.88→1.0 + alpha + blur`) |
| **§13 Haptic Harmony (`AppleHaptics.kt`)** | Trigger `LocalView.current.performHapticFeedback(...)` on the **exact state-commit frame** | `TOGGLE_ON/OFF` (switches), `SEGMENT_TICK` (wheel/speed/scrubber ticks), `CONFIRM` (download/favorite/secret unlock), `REJECT` (error/boundary), `CONTEXT_CLICK` (long-press preview open) |
| **§14 Accessibility (`LocalAppleAccessibility`)** | Reads Android `ANIMATOR_DURATION_SCALE == 0f` + user preferences (`reduceMotion`, `reduceTransparency`, `increaseContrast`) | Reduced motion swaps all springs/slides/parallax → 180ms opacity cross-fade; reduced transparency swaps glass → solid surface + 1dp hairline border |

### 3.2 Materials, Depth & Liquid Glass (`AppleMaterials.kt`)

Strict **Control Layer vs. Content Layer** separation per Apple HIG 2025/2026:

- **Control Layer (Floating Translucent Glass — `Modifier.appleGlass(...)`):**
  - Used **ONLY** on floating chrome: Floating Tab Bar, Collapsing Top Navigation Bar, Floating Bulk-Selection Pill, Bottom Sheets, Popover Context Menus, Floating Search Pill, Cast Mini-Player, Reader Floating HUD.
  - Backed by a single root `HazeState` per screen (`HazeProgressive` for **scroll edge feathering** where content passes beneath top/bottom bars — eliminating hard 1px dividers!).
  - **Specular Rim:** `0.5.dp` top-edge linear gradient highlight (`White @ 35%` in light, `White @ 18%` in dark) simulating light catching glass thickness.
  - **Thickness Hierarchy:** Small capsules (16dp blur, tight shadow) < Floating Tab Bar (24dp blur, soft ambient shadow) < Modal Sheets (32dp blur, background push-back + dimming scrim).
  - **Rule:** Never stack two translucent glass layers on top of each other; inside a glass sheet, cards use opaque/tinted grouped surfaces.
- **Content Layer (Calm Grouped Surfaces):**
  - Light: `systemGroupedBackground = #F2F2F7`, `secondarySystemGroupedBackground = #FFFFFF`, `tertiary = #F9F9FB`.
  - Dark: `systemGroupedBackground = #000000` (AMOLED-ready by default in grouped views) or `#0D0D0F`, `secondarySystemGroupedBackground = #1C1C1E`, `tertiary = #2C2C2E`.
  - Hairline separators: `0.5.dp` (`#3C3C43 @ 18%` light, `#545458 @ 38%` dark), inset to align with text labels (never crossing leading icons).
- **Continuous Corner Radii (Squircle-feeling geometry):**
  - Standardize radii tokens: `Small = 10.dp` (badges/chips), `Medium = 14.dp` (covers, grouped cards), `Large = 22.dp` (dialogs, floating bars), `Sheet = 32.dp` (bottom sheets), `Capsule = CircleShape` (pills, glass controls).

### 3.3 Optical Typography Scale (`AppleTypography.kt`)

Replaces M3's loose typography in [Typography.kt](../presentation-core/src/main/java/tachiyomi/presentation/core/theme/Typography.kt) with size-specific tracking and inverse leading (`SKILL.md §15`):

| Token | Size | Weight | Line Height | Tracking (`em`) | Usage |
|---|---|---|---|---|---|
| `largeTitle` | `34.sp` | Bold | `40.sp` (1.18) | `-0.025em` | Collapsing iOS Large Navigation Titles (Library, Updates, Browse, Settings) |
| `title1` | `28.sp` | Bold | `33.sp` (1.18) | `-0.020em` | Hero titles, Onboarding headlines |
| `title2` | `22.sp` | Bold | `27.sp` (1.23) | `-0.015em` | Section headers (Home shelves, Detail title) |
| `title3` | `20.sp` | SemiBold | `25.sp` (1.25) | `-0.010em` | Sheet headers, Empty state titles |
| `headline` | `17.sp` | SemiBold | `22.sp` (1.29) | `-0.010em` | Collapsed Nav Bar title, Dialog titles, Card primary |
| `body` | `17.sp` | Regular | `23.sp` (1.35) | `0.000em` | List rows, Descriptions, Settings rows |
| `callout` | `16.sp` | Regular | `21.sp` (1.31) | `0.000em` | Secondary descriptions, Episode summaries |
| `subheadline` | `15.sp` | Regular | `20.sp` (1.33) | `+0.002em` | Metadata subtitles, Author/Source |
| `footnote` | `13.sp` | Regular | `18.sp` (1.38) | `+0.005em` | Section footers, Timestamps, File sizes |
| `caption1` | `12.sp` | Medium | `16.sp` (1.33) | `+0.010em` | Badges, Chips, Grid titles |
| `caption2` | `11.sp` | SemiBold | `13.sp` (1.18) | `+0.015em` | Tab bar labels, Pill counters |

- **Tabular Numerals (`fontFeatureSettings = "tnum"`):** Enforced on all counters, episode numbers, download percentages, airing countdowns, video scrubbers, and statistics so digits never jitter horizontally.
- **Dynamic Type:** Every spacing/min-height scales gracefully with `LocalDensity.current.fontScale` (never hard-clip single-line rows at large accessibility font sizes).

### 3.4 Core Primitive Replacement Map

| Current Primitive | File | Apple Design Replacement |
|---|---|---|
| `Scaffold` | [Scaffold.kt](../presentation-core/src/main/java/tachiyomi/presentation/core/components/material/Scaffold.kt) | `AppleScaffold`: Full edge-to-edge canvas with `HazeState`, content scrolling *under* floating glass top & bottom bars, progressive scroll-edge blur masks, spring-animated floating action capsule (no boxy M3 FAB). |
| `AppBar` / `SearchToolbar` | [AppBar.kt](../app/src/main/java/eu/kanade/presentation/components/AppBar.kt) | `AppleLargeTopBar` & `AppleCompactTopBar`: Large bold title that smoothly collapses into a centered translucent glass header bar; circular glass back/action buttons; expandable pill search bar with instant Cancel spring. |
| `AdaptiveSheet` | [AdaptiveSheet.kt](../presentation-core/src/main/java/tachiyomi/presentation/core/components/AdaptiveSheet.kt) | `AppleSheet`: Replace `tween(350)` with velocity-aware `appleSpring(0.3f, 0.8f)`, Apple `project(v, 0.998)` detent selection (half/full/dismiss), `rubberband()` past top, centered grabber capsule (`36x5.dp`), translucent glass/grouped container, and **parent screen push-back** (`scale = 0.94f`, `cornerRadius = 16.dp`, dimming scrim) via `OverlaySheetScene`. |
| `AlertDialog` | [AlertDialog.kt](../presentation-core/src/main/java/tachiyomi/presentation/core/components/material/AlertDialog.kt) | `AppleAlertDialog`: Frosted glass card (`22.dp` radius), centered `headline` title + `footnote` body, crisp hairline action dividers or soft tinted pill buttons, destructive red tint, materialize spring (`scale 1.08→1.0 + alpha`). |
| `DropdownMenu` | [DropdownMenu.kt](../app/src/main/java/eu/kanade/presentation/components/DropdownMenu.kt) | `AppleContextMenu`: Translucent popover anchored to trigger (`TransformOrigin`), `14.dp` radius, leading/trailing icons, grouped hairline dividers, destructive actions in system red, tactile highlight on drag-over. |
| `Tabs` / `TabbedScreen` | [TabbedScreen.kt](../app/src/main/java/eu/kanade/presentation/components/TabbedScreen.kt) | `AppleSegmentedControl` (for 2–3 tabs like Anime/Manga Updates, History, Categories, Stats, Storage, Downloads) with sliding spring thumb pill; scrollable glass pill strip (for 4+ tabs like Browse / Library Categories). |
| `SettingsItems` & `BasePreferenceWidget` | [BasePreferenceWidget.kt](../app/src/main/java/eu/kanade/presentation/more/settings/widget/BasePreferenceWidget.kt) | **Inset Grouped Lists**: Rounded `14.dp` cards on grouped canvas, 28dp colored squircle leading icon badges (Apple Settings style), trailing value + chevron, Cupertino sliding thumb Switch with spring & haptic tick, smooth continuous Slider with thumb expansion on drag. |
| `PullRefresh` | [PullRefresh.kt](../presentation-core/src/main/java/tachiyomi/presentation/core/components/material/PullRefresh.kt) | Classic Apple radial tick activity spinner revealing proportionally with rubber-banded pull distance + haptic tick at commit threshold. |
| `VerticalFastScroller` | [VerticalFastScroller.kt](../presentation-core/src/main/java/tachiyomi/presentation/core/components/VerticalFastScroller.kt) | Floating glass scroll thumb + floating index/letter pill badge while dragging, fading out smoothly when idle. |
| `AppStateBanners` | [Banners.kt](../app/src/main/java/eu/kanade/presentation/components/Banners.kt) | Compact Dynamic-Island-inspired status pill/ribbon integrated into the top safe area (Incognito dark indigo pill, Downloaded-Only teal pill, Indexing live progress capsule) instead of full-width loud M3 color bars. |
| `TwoPanelBox` & `TwoPaneSettingsScene` | [TwoPaneSettingsScene.kt](../core/navigation/src/main/kotlin/mihon/core/navigation/TwoPaneSettingsScene.kt) | iPadOS Split View: Translucent floating sidebar pane (`320.dp`) separated by a subtle shadow/hairline from the inset detail canvas, using spring push transitions instead of `materialSharedAxisX`. |

---

## 4. Screen-by-Screen Brand-New UX Blueprint

### 4.1 App Shell, Navigation & Casting (`MainActivity`, `HomeScreen`)
- **Interactive Push/Pop Transitions:** Replace `materialSharedAxisX` and `materialFadeThrough` across [MainActivity.kt](../app/src/main/java/eu/kanade/tachiyomi/ui/main/MainActivity.kt#L377-L381) and [HomeScreen.kt](../app/src/main/java/eu/kanade/tachiyomi/ui/home/HomeScreen.kt#L586-L589) with:
  - **Stack Push/Pop:** Interactive iOS parallax slide (`appleSpring(0.38f, 1.0f)`), supporting 1:1 predictive-back scrubbing.
  - **Tab Switch:** Instant crisp cross-fade (zero zoom/jank) + subtle scale pop on selected tab icon + light haptic click.
  - **Sheet Routes (`OverlaySheetScene`):** Scale-down parent screen (`0.94f`) + rounded top corners + spring slide-up sheet.
- **Floating Glass Tab Bar (Phone):**
  - Floats `12.dp` above navigation-bar inset as a translucent **Liquid Glass capsule** (`CircleShape`, blur + specular rim) with a spring-animated liquid selection pill sliding between tabs.
  - Content scrolls **underneath** with a soft bottom scroll-edge blur feather.
  - Optional scroll-to-minimize (collapses slightly on downward scroll, expands on upward scroll) + smooth tuck-away during multi-select (`ShowBottomNavEvent`).
  - **Cast Mini-Player Integration:** When `CastManager` is connected, `CastMiniController` transforms into a sleek Apple Music-style **floating glass Now-Playing bar** docked smoothly right above the floating tab bar (artwork thumbnail, title, play/pause, tap to expand `ExpandedControlsActivity`). The floating `CastBubble` adopts **2D independent X/Y springs** with edge-magnet momentum projection (`appleSpring(0.4f, 1.0f)`).
- **Tablet / Foldable Navigation (`isTabletUi()`):**
  - Replace `NavigationRail` with a sleek **iPadOS Translucent Sidebar** (icon + label rows with tinted pill selection, live unread/extension count pills, collapsible toggle).

### 4.2 Home Feed (`HomeTab` — Apple TV+ / Apple Books "Up Next")
- **Edge-to-Edge Cinematic Hero (`HomeFeedCarousel`):** Full-bleed vertical artwork extending under the transparent status bar, bottom gradient + progressive blur into the page canvas, bold `title1` typography, compact media-type pill, frosted primary **"Watch Now" / "Read Now"** CTA + glass `+` Library action, crisp capsule pagination indicators, momentum-projected horizontal paging.
- **Floating Filter Bar:** Horizontal glass capsule filter chips (`All`, `Movies`, `Series`, `Anime`, `Manga`) + floating circular Search & Updates bell icons in the top safe area.
- **Editorial Shelves (`HomeFeedCards`):**
  - **Continue Watching / Reading:** 16:9 wide cards (Anime) / crisp 2:3 cards (Manga) with frosted bottom overlay showing exact episode/chapter, remaining time/pages, slim iOS progress bar, and instant one-tap resume.
  - **Because You Watched / Recommended / Popular Movies / Series / Anime / Manga:** Generous spacing, `14.dp` continuous-corner posters, subtle drop shadow, clean rating star pill (no cluttered M3 badges), `title2` shelf headers with chevron.
- **Home Settings:** Upgraded from a raw dialog to an **Apple grouped bottom sheet** preserving every toggle (`homeShow*`, `homeMediaFilter`, `homeAutoScrollHero`, `homeHeroSource`, `homeItemsPerSection`, `homeHideCompleted`, `homeEnableTmdb`, `homeEnableAnilist`).

### 4.3 Anime & Manga Libraries (`AnimeLibraryTab`, `MangaLibraryTab`)
- **Collapsing Large-Title Glass Header:**
  - Large bold `"Anime"` / `"Manga"` title + subtle total count pill; collapses cleanly on scroll into translucent floating bar.
  - **Secret Categories Parity:** Preserve the exact **5-rapid-tap (`<=500ms`) hidden trigger** on the Library title (no visual ripple/hint, biometric gate via `secretCategoriesRequireAuth`, confirmation haptic, jump to secret tab, auto-relock on tab leave/background).
  - **Glass Action Cluster:** Pill-style inline search field (supports full Mihon AST query syntax with clear visual hint chips), Filter button (illuminates with accent tint + dot indicator when active), and anchored `AppleContextMenu` (`Update Library`, `Update Category`, `Random Entry`, `Sync Now`).
- **Category Switcher:** Sleek floating glass pill strip (with spring sliding indicator) directly under the header, linked 1:1 to `HorizontalPager` swipe offset.
- **Refined Library Cards (All 4 Display Modes Preserved):**
  - `CompactGrid`, `ComfortableGrid`, `CoverOnlyGrid`, `List` (all column/row sliders preserved).
  - **Badges Redesign:** Replace stacked rectangular M3 badges with minimal, high-contrast **translucent dark-glass corner capsules** (tabular numerals for unread/unseen + download count, subtle icon for Local/Language).
  - **Continue Button:** Frosted circular play/read orb anchored cleanly in the bottom-right corner (`applePressable`).
  - **Long-Press Peek & Multi-Select:** Long-press gives an immediate haptic + tactile lift (`scale 1.03f` + selection checkmark ring); enters **Selection Mode** with a **floating glass bottom action pill** (`Categories`, `Mark Seen/Read`, `Unseen/Unread`, `Download`, `Migrate`, `Reset Custom Info`, `Delete`) and top `Select All / Invert / Done` capsule.
- **4-Tab Library Settings Sheet:** Translucent `AppleSheet` with top `AppleSegmentedControl` (`Filter`, `Sort`, `Display`, `Group`) and inset grouped rows inside each tab (preserving every tri-state filter, tracker filter, airing-time sort, random refresh, and SY grouping option).

### 4.4 Anime & Manga Detail Screens (`AnimeRoute`, `MangaRoute` — Apple TV+ Signature View)
- **Hero Poster Transition (`SharedTransitionLayout`):** Tapping any poster in Home, Library, Updates, History, or Browse **morphs smoothly** from the thumbnail's exact screen coordinates into the Detail hero cover with `appleSpring(0.38f, 0.85f)` — and reverses symmetrically on back swipe!
- **Full-Bleed Atmospheric Header:**
  - Supports `CoverBasedTheme` (uses cover palette as a soft ambient radial tint & button accent while keeping content ultra-legible), `usePanoramaCoverMangaInfo`, and `topAlignCover`.
  - Floating translucent circular Back, Download menu, Share, and `...` `AppleContextMenu` (`Refresh`, `Edit Categories`, `Edit Notes`, `Edit Info`, `Migrate`, `Source Preferences`, `Related`, plus Anime-only: `Skip Intro Length`, `Audio Language`, `Auto-Download`, `Detect OP/ED`).
  - **Poster + Cover/Background Gallery:** Tap cover → full-screen **interactive dismissible lightbox** (1:1 vertical drag with rubber-banding & velocity-projected dismiss, pinch-to-zoom, 2-page Cover + Background switcher for Anime, Save/Share/Set Custom/Delete Custom).
- **Clear Primary Action Hierarchy (`SKILL.md §16 Simplicity`):**
  - Full-width high-prominence pill CTA (**"Resume Ep. 12"** / **"Start Reading"**) replacing the floating bottom-right M3 FAB (with a compact floating glass resume pill appearing only once the primary CTA scrolls out of view!).
  - Clean 4-item glass icon button strip below CTA: **Library (Favorite / long-press Categories)**, **Track (with count badge & sync spinner)**, **Release Interval**, **WebView (long-press copy URL)**.
- **Information & Rich Metadata:**
  - Smooth spring-expanding synopsis (supports inline `imagesInDescription`), horizontal scrolling genre capsules, **Personal Notes** inset card (opens Compose rich-text/Markdown `Anime/MangaNotesRoute`), **Cast Row** (circular/portrait Apple TV-style actor cards), and **Related Anime/Manga** horizontal shelf (expanding cleanly to full grid screen).
- **Seasons (`FetchType.Seasons`) & Episodes/Chapters List:**
  - Live **Next Episode Airing Countdown** rendered as an inset glass status pill with tabular numerals.
  - Inset grouped episode/chapter rows with optional episode thumbnails & summaries, file size, timestamps, clean circular download progress ring (morphing into checkmark), and **momentum-based swipe actions** (Bookmark, Fillermark, Seen/Read, Download) with rubber-banding past the commit threshold and crisp haptic snap.
  - **Overlay Sheets:** `Anime/MangaTrackInfoDialogRoute`, `EpisodeOptionsDialogRoute`, `Episode/Chapter/SeasonSettingsDialog` rendered as stacked iOS sheets with background dimming & push-back.
  - **Tablet (`TwoPanelBox`):** Left fixed atmospheric Hero & Info column; right independent scrolling Episodes/Chapters/Seasons inset list.

### 4.5 Updates & History (`UpdatesTab`, `HistoriesTab`)
- **Top Control:** Large title + `AppleSegmentedControl` (`Anime` | `Manga`) + trailing glass action orbs (Updates: Calendar icon → `UpcomingAnime/MangaRoute`, Refresh; History: expandable Search pill, Clear All).
- **Grouped Timeline:** Sticky translucent date headers (`Today`, `Yesterday`, formatted dates) over inset grouped cards with rounded cover thumbnails, crisp status typography, circular download rings, and one-tap Play/Read/Resume.
- **Upcoming Calendar (`mihon/feature/upcoming`):** Redesigned in the style of **Apple Calendar** — clean month grid with accent dots for scheduled releases, smooth horizontal month paging, and an inset list of expected releases below the selected day.

### 4.6 Browse, Feeds, Extensions, Search & Batch Migration (`BrowseTab` + Routes)
- **Browse Shell:** Large title `"Browse"` + floating glass pill strip (`Feed`, `Anime`, `Manga`, `Extensions`, `Migrate` — respecting `hideFeedTab` and `feedTabInFront` exactly) + prominent pill **Global Search** bar (iOS Spotlight / App Store Search feel).
- **Feed Tab & Source Feed (`FeedScreen`, `SourceFeedScreen`):** Editorial horizontal poster carousels with header actions and smooth drag-to-reorder sheet (`FeedOrderScreen`, `SourceFeedOrderScreen`).
- **Sources & Extensions (App Store Aesthetic):**
  - Inset grouped rows with rounded `10.dp` extension/repo icons, language pills, subtle Content Warning capsules (`ContentWarningLabel`), and crisp tinted pill **"Get" / "Update" / "Open"** buttons with inline circular progress ring during install.
  - `Anime/MangaExtensionDetailsRoute`: App Store product-page layout (icon + version + Uninstall/Trust buttons, grouped source toggles, per-source prefs, Anime Hoster Priority & Hoster Cache controls).
  - `ExtensionStoresRoute`: Clean grouped repo cards with visibility switches, repo icons, and sheet-based URL addition.
- **Source Browse (`BrowseAnime/MangaSourceRoute`):** Collapsing glass header with Popular/Latest segmented toggle, saved search chips, filter pill opening a clean `AppleSheet` filter builder (`SourceFilterAnime/MangaDialog`), autocomplete popover, and 3 display modes.
- **Global Search (`GlobalAnime/MangaSearchRoute`):** Immediate keyboard focus, live scoped filter pills (All / Pinned / Installed), horizontal poster rails per source with shimmer loading placeholders and long-press quick-add.
- **Batch Migration (`Anime/MangaMigrationConfigRoute`, `Anime/MangaMigrationListRoute`, `MigrateSeasonSelectRoute`):** Streamlined 2-step iOS sheet/screen workflow: drag-reorder source priority list with tactile lift + option toggles → clean side-by-side Old vs. New comparison cards with instant match-picker sheet and live progress header.
- **WebView (`WebViewRoute`):** Safari-style compact translucent bottom navigation bar (Back, Forward, Refresh, Share, Open in Browser, Clear Cookies) + minimalist top domain capsule.

### 4.7 Manga Reader (`ReaderActivity`, `presentation/reader/*`)
- **Zero-Touch Viewer Parity:** Keep all three rendering engines (**Pager**, **Webtoon**, **WebGPU + custom WGSL shaders**) and all input paths (Volume keys, Keyboard shortcuts, Samsung S-Pen, E-Ink `DisplayRefreshHost`, Brightness/ColorFilter overlay, Navigation tap-zone overlay) 100% intact.
- **Apple Books-Inspired Floating Glass HUD (`ReaderAppBars`):**
  - Top bar: Floating translucent glass header with Title/Chapter, Bookmark toggle, WebView, Share, and subtle expandable `ExhUtils` pill bar (Auto-Scroll toggle, frequency stepper, Retry Failed).
  - Bottom `ChapterNavigator`: Floating glass capsule scrubber with **1:1 direct thumb tracking**, subtle thumbnail/page bubble preview while scrubbing, tabular `Page X of Y`, and prev/next chapter orbs (also cleanly styled in **Vertical Left/Right Navigator** modes with height slider parity).
  - `BottomReaderBar`: Floating glass action dock preserving customizable `enabledButtons` (Reading Mode, Orientation, Crop Borders, Page Layout, Shift Page, WebView, Share, Settings).
  - **Spring Show/Hide:** HUD materializes with `appleSpring(0.32f, 1.0f)` (subtle slide + fade, zero single-tap delay when double-tap isn't needed).
- **Reader Settings Sheet (`ReaderSettingsDialog`):** Compact translucent `AppleSheet` with 3-way `AppleSegmentedControl` (`Reading Mode / WebGPU`, `General`, `Color Filter`). Switching to `Color Filter` smoothly dismisses the background dim and shrinks the sheet height so the user sees live manga color/shader adjustments underneath in real time! Full parity for WebGPU WGSL reorderable filter lists, custom parameters, upscaler/downscaler pickers, and dual-page options.
- **Page Actions Sheet (`ReaderPageActionsDialog`):** iOS Share-sheet-style grid with live page preview (dual-page selector when applicable) + Save, Share, Copy, Set as Cover.

### 4.8 Anime Player & Casting (`PlayerActivity`, `presentation/player/*`, `ui/player/cast/*`)
- **Zero-Touch Engine Parity:** Keep `AniyomiMPVView` (`SurfaceView`), `VideoCacheProxy`, `NextEpisodePreloader`, `HosterLoader`/`HosterCache`/`HosterPriority`, `TorrServer`, `LocalHttpServerService`, `ExternalIntents`, `NetworkStreamSource`, PiP, Samsung S-Pen, and foldable `PlayerWindowLayoutObserver` (tabletop posture!) 100% intact.
- **Apple TV / AVPlayerViewController Floating HUD (`PlayerControls`):**
  - Controls sit inside cohesive **smoked-glass floating capsules** (dark semi-opaque fill + crisp `0.5.dp` specular white rim, readable over bright and dark anime frames without `SurfaceView` blur artifacts).
  - **Top Capsule Cluster:** Left pill (`Close/Back` + Title & Episode trigger for `EpisodeListDialog`); Right pill (`Auto-Play` compact switch, `Cast` / AirPlay-style icon, `Subtitles`, `Audio`, `Quality`, `More`).
  - **Center Transport:** Clean, balanced circular glass buttons (`Prev`, prominent `Play/Pause`, `Next`) with pointer-down tactile scale (`0.90f`) and cross-fading play/pause icon.
  - **Bottom Scrubber Capsule:** Slim timeline bar that **expands vertically** on finger grab (classic Apple TV/iOS AVPlayer detail!), displaying buffer fill, chapter/OP-ED notch ticks, live floating **Thumbnail Preview** card above finger, and tabular elapsed / remaining time toggle.
  - **Bottom Utility Row:** Lock, Rotate, Speed pill, Chapter pill (left); Primary Custom Lua Button, **Skip Intro / OP-ED floating glass pill with smooth radial countdown**, PiP, Aspect Ratio (right).
- **Fluid Gesture HUDs (`GestureHandler.kt`):**
  - Left/Right vertical brightness & volume drags show sleek **Control Center-style vertical glass pill meters** (auto-expanding with rubber-band stretch at 0% and 100%/boost cap!).
  - Horizontal seek / swipe-speed drags show a centered floating glass delta/speed capsule with haptic ticks at 0.25x increments (`SwipeSpeed.kt`).
  - Double-tap seek displays refined radial ripple + crisp tabular `+10s` / `-10s` skip pill (honoring all user toggles: ovals/icon/time).
- **Non-Blocking Translucent Side Panels (`PlayerPanels.kt`):**
  - `SubtitleSettingsPanel`, `SubtitleDelayPanel`, `AudioDelayPanel`, `VideoFiltersPanel` slide cleanly from the right edge (`appleSpring(0.32f, 1.0f)`) with **no dimming scrim** (`SKILL.md §12 "separate to keep flow"`), honoring user `panelOpacity` and gesture pass-through.
- **Player Sheets & Cast UI:**
  - `SubtitleTracksSheet`, `AudioTracksSheet`, `QualitySheet` (incl. in-player download & `HosterPrioritySheet` drag-reorder), `ChaptersSheet`, `PlaybackSpeedSheet`, `MoreSheet`, `ScreenshotSheet`, `EpisodeListDialog`, `CastSheet`, `CastControlSheet`, and `ExpandedControllerScreen` all adopt the unified dark smoked-glass sheet language (with Apple Music/TV-style artwork + scrubber + device switcher on `ExpandedControlsActivity`).

### 4.9 More Tab, Tools & ALL 21 Settings Screens
- **More Tab (`MoreScreen`):** Clean Apple Settings / Account-hub aesthetic:
  - Subtle branded header card + quick-toggle inset group (**Downloaded Only**, **Incognito Mode** with Cupertino switches).
  - Dynamic moved tab item (from `NavStyle`) + Tools inset group (**Download Queue** with live status pill, **Categories**, **Statistics**, **Network Stream**, **Data & Storage**).
  - App Preferences inset group (**Settings**, **Player Settings**) + Footer group (**Support Us**, **About**, **Help**) — every row styled with a `28.dp` colored squircle icon badge + trailing chevron.
- **ALL 12 Main Settings + 9 Player Settings Screens (Instant Leverage!):**
  - Because every settings screen renders through `PreferenceScreen` and `eu/kanade/presentation/more/settings/widget/*`, migrating those ~16 shared preference widgets transforms **all 21 settings screens** at once into authentic **iOS Inset Grouped Settings**:
    - Uppercase muted section headers (`footnote`), rounded `14.dp` grouped cards, hairline inset dividers, Cupertino switches, trailing current-value summaries + chevrons, spring-animated list pickers, and a centered **iPadOS Two-Pane Split View** (`TwoPaneSettingsScene`).
  - **New Accessibility Group in `SettingsAppearanceScreen`:** Expose **Reduce Motion**, **Reduce Transparency**, and **Increase Contrast** toggles (bridged automatically with system settings + `playerPreferences.reduceMotion`).
  - **Custom Screens Polish:**
    - `AppThemePreferenceWidget` & `AppCustomThemeColorPickerRoute`: Live mini iOS-style phone preview cards showing the neutral canvas + accent tint + glass pill for each of the 21 themes & custom color wheel.
    - `SettingsSearchRoute`: Spotlight-style search bar with instant grouped results and section breadcrumbs.
    - `DownloadQueueRoute` (+ `AnimeDownloadIssuesRoute`), `CategoryRoute` (incl. Hidden/Secret toggles), `StatsRoute` (Apple Health/Screen-Time style summary cards with tabular numbers), `StorageRoute` (Apple iPhone Storage segmented bar chart!), `NetworkStreamRoute`, `PlayerSettingsCustomButtonRoute`, `PlayerSettingsEditorRoute` & `CodeEditRoute` (clean monospace syntax-highlighted editor with floating save/undo pill), `LogViewerRoute`, `CreateBackupRoute` / `RestoreBackupRoute`, `SettingsDiscordAccountsRoute`.
- **Legacy XML Layout Migration (6 Files Eliminated/Modernized):**
  - Migrate `edit_anime_dialog.xml` & `edit_manga_dialog.xml` → Compose `AppleSheet` (`EditAnimeSheet` / `EditMangaSheet`) with grouped text fields, tag chip editor, status picker, and cover switcher.
  - Migrate `discord_login_activity.xml` → Compose WebView shell matching `WebViewRoute`.
  - Remove unused `dialog_stub_textinput.xml` / `pref_widget_switch_material.xml` if orphaned after Compose conversion; keep `player_layout.xml` strictly as the minimal `AniyomiMPVView` surface host.

### 4.10 Onboarding, Security Lock, Crash Screen & Glance Widgets
- **Onboarding (`OnboardingRoute`):** Clean Apple Welcome-style 4-step flow (centered hero icon, `title1` heading, generous breathing room, floating full-width pill Continue button, interactive spring transitions across Theme, Storage, Permissions, and Guides/Restore).
- **Biometric Unlock (`UnlockActivity`), App Migrating (`AppMigratingScreen`), New Update (`NewUpdateRoute`), Support Us (`SupportUsRoute`), Crash Screen (`CrashActivity`):** Minimalist centered typography, clean frosted action pills, crisp progress ring.
- **Glance AppWidgets (`presentation-widget`):** Clean Apple-widget-inspired rounded `24.dp` container, tighter poster grid with `10.dp` inner concentric radii, bold compact header, and clean lock-screen/cover-screen variants (preserving all 4 receivers including Samsung Cover Screen).

---

## 5. Phased Implementation Roadmap (8 Shippable Slices)

Every phase compiles, passes tests, and leaves the app fully usable — avoiding an unmergeable big-bang branch.

| Phase | Scope & Key Modules | Exit Criteria |
|---|---|---|
| **Phase 0: Dependencies & Benchmarks** | Add `dev.chrisbanes.haze` to `gradle/libs.versions.toml` & `presentation-core`; capture baseline startup & scroll frame timings using `:macrobenchmark`. | Gradle builds clean; baseline jank/frame metrics recorded. |
| **Phase 1: Apple Design System (`presentation-core`)** | Build `AppleMotion` (springs, `project`, `rubberband`, `applePressable`), `AppleHaptics`, `LocalAppleAccessibility`, `AppleMaterials` (3-tier glass + Haze), `AppleTypography`, `AppleColorScheme` adapter (for all 21 `AppTheme`s + AMOLED + `CoverBasedTheme`), and replace `Scaffold`, `AdaptiveSheet`, `AlertDialog`, `Button`, `Slider`, `Tabs`, `PullRefresh`, `VerticalFastScroller`, `Empty/Loading/InfoScreen`. | Component gallery `@Preview` suite passes; reduced-motion & reduced-transparency verified; zero M3 ripple/tween left in core primitives. |
| **Phase 2: App Shell & Navigation 3** | Upgrade `MainActivity` (`SharedTransitionLayout` root, interactive parallax Nav3 transitions, `AppStateBanners` dynamic status pills, `CastBubble` 2D springs), `OverlaySheetScene` (parent scale-down + dim), `TwoPaneSettingsScene` (iPad split view), `HomeScreen` (Floating Liquid Glass Tab Bar + iPad Sidebar + `CastMiniController` floating pill), and `AppBar` / `TabbedScreen` / `DropdownMenu`. | All 7 top-level tabs, `NavStyle`, predictive back parallax, tab reselect/long-press, and Cast mini-controller work identically with zero regressions. |
| **Phase 3: Settings, More & Tools (High-Leverage Sweep)** | Rebuild `eu/kanade/presentation/more/settings/widget/*` + `PreferenceScreen` into iOS Inset Grouped Lists; redesign `MoreScreen`, `DownloadQueue`, `AnimeDownloadIssues`, `Categories` (incl. hidden/secret), `Stats`, `Storage` (segmented storage bar), `NetworkStream`, `CodeEdit`, `LogViewer`, `Onboarding`, `NewUpdate`, `SupportUs`, `UnlockActivity`, `CrashScreen`, and migrate `discord_login_activity.xml`. | All 12 Main Settings + 9 Player Settings screens + all 6 tool screens visually transformed with 100% preference parity + new Accessibility toggles. |
| **Phase 4: Home Feed & Libraries** | Redesign `HomeFeedScreen` (cinematic hero + editorial shelves + settings sheet) and `AnimeLibraryScreen` / `MangaLibraryScreen` (collapsing large title, 5-tap Secret Category unlock, pill category pager, 4 display modes with glass corner capsules, long-press selection + floating glass bulk toolbar, 4-tab `AppleSheet` settings). | All display modes, AST query search, filters, sorts, SY grouping, bulk actions, and Secret Categories pass parity checks. |
| **Phase 5: Anime & Manga Detail Screens** | Redesign `AnimeScreen` & `MangaScreen` with `SharedTransitionLayout` poster morph, full-bleed atmospheric `CoverBasedTheme` hero, prominent Play/Read CTA, glass action bar, expandable synopsis/notes/cast/related, Seasons grid, momentum swipe episode/chapter rows, interactive cover/background lightbox, overlay Track & Episode Options sheets, and migrate `edit_anime_dialog.xml` & `edit_manga_dialog.xml` to Compose. | Phone & tablet two-pane layouts, all episode/chapter/season filters, swipe actions, cover editing, and trackers pass parity checks. |
| **Phase 6: Updates, History, Browse, Search & Migration** | Redesign `UpdatesScreen` (+ Apple Calendar `UpcomingScreen`), `HistoryScreen`, `BrowseTab` (Feeds, Sources, App Store-style Extensions & Repos, Source Browse + Filters + Saved Searches, Global Search, Batch Migration Config/List, Season Migration, Safari-style `WebViewScreen`). | Full browse/install/migrate/search flow verified end-to-end. |
| **Phase 7: Manga Reader & Anime Player HUDs** | Redesign `ReaderAppBars`, `ChapterNavigator` (horizontal + vertical), `BottomReaderBar`, `ReaderSettingsDialog` (live color/WebGPU shader preview), `ReaderPageActionsDialog`; redesign `PlayerControls` (smoked-glass capsules over MPV `SurfaceView`), `GestureHandler` Control-Center meters, `PlayerPanels` (no-scrim glass side panels), `PlayerSheets`, `CastSheet`, `ExpandedControllerScreen`. | All 3 reader engines (Pager/Webtoon/WebGPU), E-Ink flash, S-Pen, keyboard/volume keys, MPV playback, gestures, tabletop foldables, PiP, custom Lua buttons, and both Cast backends verified. |
| **Phase 8: Glance Widgets, Motion Polish & Verification** | Redesign all 4 `presentation-widget` Glance widgets (concentric rounded geometry + lock/cover screen parity); run slow-motion frame-by-frame motion review (`SKILL.md §17`), `:macrobenchmark` comparison against Phase 0, and full accessibility/device-tier sweep (API 26 emulator, API 31+, API 35+, low-RAM, dark/AMOLED, large font scale). | Frame times meet/beat Phase 0 baseline; 100% parity matrix signed off. |

---

## 6. Master 100% Feature Parity Verification Matrix

Every feature audited in this repository is tracked below. No phase is complete until its rows are verified.

### App Shell, Navigation & Security
- [ ] All 11 Activities intact (`MainActivity`, `CrashActivity`, `DeepLinkAnime/MangaActivity`, `ReaderActivity`, `PlayerActivity`, `ExpandedControlsActivity`, `UnlockActivity`, `WebViewActivity`, `Anime/MangaExtensionInstallActivity`, `TrackLoginActivity`, `GoogleDriveLoginActivity`, `DiscordLoginActivity`)
- [ ] Deep links (`add-repo`, `extension-store`, `.tachibk` restore, OAuth callbacks, 5 launcher shortcuts, Leanback TV launcher, Android Assist URLs)
- [ ] Startup flow: Splash screen, `AppMigratingScreen` (1s min gate), App Update check (`NewUpdateRoute`), Extension update check, First-run `OnboardingRoute`, 6-month `ShowDonationCampaign`, post-migration changelog
- [ ] `AppStateBanners`: `Indexing` > `DownloadedOnly` > `IncognitoMode` priority; turning off Incognito pops source routes
- [ ] `HomeScreen` 7 `TopLevelRoute`s, `NavStyle` (4 presets moving 1 tab to More), `showHomeTab`, `showNavUpdates`, `showNavHistory`, `bottomBarLabels`, `startScreen`, `tabletUiMode`
- [ ] Tab badges (Updates anime+manga count, Browse anime+manga ext updates) & all tab reselect/long-press shortcuts (Library→Settings, Updates→Downloads, Browse→Global Search, Home→Home Settings)
- [ ] Biometric/PIN App Lock, Idle Timeout, Hide Notification Content, `FLAG_SECURE` modes (Always/Incognito/Never)

### Themes & Visual Preferences
- [ ] All 21 active `AppTheme`s + Light/Dark/System + Pure Black AMOLED + Custom Color Picker (`9 PaletteStyle`s) + `MONET` dynamic color
- [ ] `CoverBasedTheme` (`9 PaletteStyle`s) + `usePanoramaCoverMangaInfo` + `topAlignCover`
- [ ] Locale/App Language (`AppLanguageRoute`), Date Format, Time Format, Relative Timestamps, Episode/Chapter timestamps, `imagesInDescription`
- [ ] Accessibility: Reduce Motion (synced with system + player setting), Reduce Transparency, Increase Contrast, Dynamic Type scaling

### Home Feed & Libraries
- [ ] Home Feed: 5 media filter chips, Hero auto-scroll carousel (TMDB/AniList), Continue Watching/Reading (direct play/read), Because You Watched, Recommended, Popular Movies/Series/Anime/Manga, `HomeFeedSettingsDialog` (all toggles + items per section)
- [ ] Anime & Manga Libraries: Inline AST query search, Pull-to-refresh, Global Search fallback, Random Entry, Sync Library Now, Update Library/Category
- [ ] **Secret Categories:** Hidden categories never shown; Secret categories stripped from all views until 5 rapid taps (`<=500ms`) on title + optional biometric auth + auto-relock on leave/background
- [ ] 4 Display Modes (`CompactGrid`, `ComfortableGrid`, `CoverOnlyGrid`, `List`), portrait/landscape column/row sliders, all badges (Downloaded, Unseen/Unread, Local, Language), Continue button, Category Tabs & Count toggles
- [ ] Multi-select + Range-select + Bulk Actions: Categories (tri-state), Mark Seen/Read, Unseen/Unread, Download, Batch Migrate, Reset Custom Info, Delete (entry and/or downloads)
- [ ] 4-Tab Library Settings: Filter (Downloaded/Unseen/Started/Bookmarked/Completed/Custom Interval/Per-Tracker), Sort (all 11 sorts incl. Airing Time & Random refresh), Display, SY Group (Default/Source/Tag/Status/Track Status/Ungrouped)

### Detail Screens (Anime & Manga)
- [ ] Phone single-scroll + Tablet `TwoPanelBox` split view
- [ ] Cover lightbox (Anime 2-page Cover + Background: Save/Share/Custom/Delete; Manga Cover)
- [ ] Favorite (w/ remove confirmation, duplicate detection + migrate), Long-press Categories, Tracking overlay sheet (`16 trackers` incl. 4 enhanced), Fetch Interval dialog, WebView (tap/long-press copy)
- [ ] Expandable Markdown/HTML description + inline images, Genre chips (search/copy), Personal Notes rich editor (`Anime/MangaNotesRoute`), Cast Row (`showCast`), Related Anime/Manga (inline/button/overflow + full screen)
- [ ] Anime `FetchType.Seasons` grid/list + `SeasonSettingsDialog` + `MigrateSeasonSelectRoute`
- [ ] Live Next Episode Airing countdown, Missing Episode/Chapter indicator, File Size display, Episode Previews & Summaries toggles
- [ ] Configurable swipe start/end actions, Multi-select bulk bar (Bookmark, Fillermark, Seen/Read, Mark Previous, Download, Delete, Set Date Override, Play Internal/External), Download dropdown (Next 1/5/10/25/Custom/Unread/All)
- [ ] Edit Info (`EditAnimeDialog` / `EditMangaDialog` migrated to Compose), Source Preferences, Anime-only toolbar dialogs (Skip Intro Length, Per-Anime Audio Language, Per-Anime Auto-Download, Detect OP/ED)

### Updates, History & Browse
- [ ] Updates: Anime/Manga tabs, Date grouping, Upcoming Calendar (`UpcomingAnime/MangaRoute`), Download progress, Episode Quality sheet (`EpisodeOptionsDialogRoute`), Multi-select (Bookmark/Fillermark/Seen/Download/Delete)
- [ ] History: Anime/Manga tabs, Inline search, Clear All, Resume button, Delete single/all, Add to Library (duplicate/category/migrate)
- [ ] Browse: Feed tab (`hideFeedTab`, `feedTabInFront`, `FeedOrderScreen`), Anime/Manga Sources (Pinned/Last Used/Language/Hide/Filter/Prefs), Anime/Manga Extensions (Search/Update All/Trust/Content Warnings/Details/Hoster Priority & Cache/Extension Stores), Migrate Sources + Batch Migration Config & List + Smart Search, Source Browse (Popular/Latest/Filters/Saved Searches/AutoComplete/SourceFeedScreen), Global Search, WebView

### Manga Reader
- [ ] All 3 Viewers: Pager (R2L/L2R/Vertical, Double Pages, split/invert/rotate/shift/center margin), Webtoon (auto-detect, side padding, crop, double-tap zoom), **WebGPU** (reorderable Image & Tile WGSL filters, shader parameters, upscaler/downscaler, cutout/transition/dual-page settings)
- [ ] HUD & Tools: Top bar, SY `ExhUtils` (Auto-Scroll, frequency, Retry All), Horizontal & Vertical (Left/Right + height) `ChapterNavigator`, customizable `BottomReaderBar`, live-preview `ReaderSettingsDialog` (Brightness `-75..100`, RGBA Color Filter + BlendModes, Grayscale, Invert), `ReaderPageActionsDialog` (dual-page aware), E-Ink `DisplayRefreshHost`, Tap-zone overlay, Volume keys, Keyboard shortcuts, Samsung S-Pen, Discord RPC

### Anime Player & Casting
- [ ] MPV Engine + `VideoCacheProxy` + `NextEpisodePreloader` + `HosterLoader`/`Cache`/`Priority` + `TorrServer` + `LocalHttpServerService` + `ExternalIntents` + `NetworkStreamRoute`
- [ ] Gestures: Tap, Double-Tap (Left/Center/Right configurable + ovals/triangles/cumulative text), Long-Press Screenshot, Horizontal Seek OR Swipe Speed, Vertical Brightness & Volume (swappable + software boost >100%)
- [ ] Controls: Lock/Unlock, Episode List dialog, Auto-Play, Cast + Send-to-Cast, Subtitles/Audio/Quality/More sheets (incl. in-player Download & Hoster Priority reorder), Chapters sheet, Speed sheet, Screenshot sheet, Primary Custom Lua Button, Skip Intro / AniSkip / OP-ED countdown, PiP (`PipActions`), Aspect Ratio, Seeker with buffer/chapters/Thumbnail Preview, Foldable Tabletop posture, S-Pen
- [ ] Floating Side Panels: `SubtitleSettingsPanel`, `SubtitleDelayPanel`, `AudioDelayPanel`, `VideoFiltersPanel` (opacity + pass-through gestures)
- [ ] Casting: Google Cast + Direct CastV2 (Play-Services-free), `CastMiniController`, `CastBubble`, `CastSheet`, `CastControlSheet`, `ExpandedControlsActivity`, Cast Subtitle Settings, `CastProgressSync`

### More, Tools, Settings & Widgets
- [ ] More Screen + Download Queue (reorder/sort/pause/cancel + `AnimeDownloadIssuesRoute`) + Categories (hidden/secret) + Statistics + Storage Manager + Network Stream
- [ ] All 12 Main Settings screens + `SettingsSearchRoute` (incl. 16 Trackers, Discord Partner SDK multi-account RPC, Backup/Restore/Export CSV, Cloud Sync [SyncYomi + Google Drive], Security, DoH/FlareSolverr/Data Saver/Shizuku/WebGPU/LogViewer/DebugInfo/WorkerInfo/BackupSchema, About/Licenses)
- [ ] All 9 Player Settings screens + `SettingsSearchRoute(isPlayer=true)` (incl. Custom Lua Buttons CRUD/editor, MPV File Editor + Syntax-Highlighted `CodeEditRoute`, TorrServer)
- [ ] All 4 Glance AppWidgets (Anime & Manga Homescreen + Lock/Samsung Cover Screen + App Lock state) & 13 Notification Channels
