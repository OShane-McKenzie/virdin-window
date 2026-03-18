# VirdinWindow

A custom Compose Desktop window library built for the **Virdin Linux desktop environment**. VirdinWindow replaces the native window frame with a fully composable, themeable window shell featuring liquid glass visuals, intelligent edge snapping, and a flexible title bar decoration system.

---
[![](https://jitpack.io/v/OShane-McKenzie/virdin-window.svg)](https://jitpack.io/#OShane-McKenzie/virdin-window)
---
## Features

- **Liquid glass rendering** via `io.github.fletchmckee.liquid` on both the title bar and window background
- **Edge snap with zone hints** -- drag a window to any screen edge or corner to snap it to one of 7 predefined zones, with a translucent overlay hint rendered in real time
- **Snap button controls** in the title bar for instant left/right snapping without dragging
- **Drag-to-restore** from snapped or maximized states, with proportional cursor offset preservation
- **Double-click to maximize/restore** directly on the title bar
- **5 button layout positions** covering grouped and separated close/maximize/minimize arrangements
- **Fully serializable config** -- `VirdinWindowConfig` is `@Serializable`, making user preference persistence straightforward
- **Transparent, undecorated window** with configurable corner roundness and border color
- **Minimum size enforcement** via a component listener attached at window creation

---


## Installation

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// build.gradle.kts
dependencies {
    implementation("com.github.OShane-McKenzie:virdin-window:1.0.0-ALPHA")
}
```

## Snap Zones

When dragging, VirdinWindow monitors the cursor position against screen edges. Crossing a threshold of 70px triggers a zone hint overlay and snaps on release.

| Zone | Trigger |
|---|---|
| `LEFT` | Left edge |
| `RIGHT` | Right edge |
| `TOP` | Top edge (maximizes) |
| `TOP_LEFT` | Top-left corner |
| `TOP_RIGHT` | Top-right corner |
| `BOTTOM_LEFT` | Bottom-left corner |
| `BOTTOM_RIGHT` | Bottom-right corner |

Snap bounds respect screen work area insets (taskbar, dock, etc.) via `Toolkit.getScreenInsets`.

A **snap cooldown** (1 second) prevents the hint from immediately re-triggering after a restore operation.

---

## Quick Start

```kotlin
fun main() = application {
    VirdinWindow(
        onCloseRequest = ::exitApplication,
        title = "My App"
    ) {
        // your content here
    }
}
```

With a custom config:

```kotlin
VirdinWindow(
    config = VirdinWindowConfig(
        titleBarColor            = 0xFFFFD84A,
        titleBarTransparency     = 0.8f,
        windowBackgroundColor    = 0xFFE1E1E1,
        windowBackgroundTransparency = 0.98f,
        windowTopStartRoundness  = 13,
        windowTopEndRoundness    = 13,
        windowBottomStartRoundness = 13,
        windowBottomEndRoundness = 13,
        borderColor              = 0xFFFFD84A,
        snapHintColor            = 0xFFFFD84A,
        titleColor               = 0xFF000000,
        buttonPosition           = ButtonPosition.CLOSED_START
    ),
    onCloseRequest = ::exitApplication
) {
    // your content here
}
```

---

## API Reference

### `VirdinWindow`

```kotlin
@Composable
fun VirdinWindow(
    config: VirdinWindowConfig = virdinWindowConfigDefaults(),
    title: String = "Virdin Window",
    onCloseRequest: () -> Unit = {},
    state: WindowState = rememberWindowState(...),
    windowButtonColors: VirdinWindowButtonColors = virdinDefaultWindowButtonColors(),
    alwaysOnTop: Boolean = false,
    resizable: Boolean = true,
    enabled: Boolean = true,
    focusable: Boolean = true,
    onPreviewKeyEvent: (KeyEvent) -> Boolean = { false },
    onKeyEvent: (KeyEvent) -> Boolean = { false },
    onScreenConfig: (ScreenConfig) -> Unit = {},
    titleBarContent: @Composable RowScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit = {}
)
```

`titleBarContent` renders inside the title bar row alongside the window decorations. `content` fills the window body below the title bar.

---

### `VirdinWindowConfig`

| Property | Type | Description |
|---|---|---|
| `titleBarColor` | `Long` | ARGB color of the title bar background |
| `titleBarTransparency` | `Float` | Alpha applied to the title bar background (0.0 to 1.0) |
| `windowBackgroundColor` | `Long` | ARGB color of the window body background |
| `windowBackgroundTransparency` | `Float` | Alpha applied to the window background |
| `windowTopStartRoundness` | `Int` | Top-start corner radius in dp |
| `windowTopEndRoundness` | `Int` | Top-end corner radius in dp |
| `windowBottomStartRoundness` | `Int` | Bottom-start corner radius in dp |
| `windowBottomEndRoundness` | `Int` | Bottom-end corner radius in dp |
| `borderColor` | `Long` | ARGB color of the window border |
| `snapHintColor` | `Long` | ARGB color of the snap zone overlay |
| `titleColor` | `Long` | ARGB color of the title text |
| `buttonPosition` | `ButtonPosition` | Layout of window control buttons |

---

### `ButtonPosition`

| Value | Layout |
|---|---|
| `GROUPED_START` | All controls grouped at the start, title centered, extra content at end |
| `GROUPED_CENTER` | Title at start, all controls grouped in the center, extra content at end |
| `GROUPED_END` | Extra content at start, title centered, all controls grouped at end |
| `CLOSED_START` | Close at start, title centered, maximize/minimize/snap at end |
| `CLOSED_END` | Maximize/minimize/snap at start, title centered, close at end |

---

### `VirdinWindowButtonColors`

```kotlin
data class VirdinWindowButtonColors(
    val closeButtonColor: Color,
    val closeButtonHintColor: Color,
    val maximizedButtonColor: Color,
    val maximizedButtonHintColor: Color,
    val minimizedButtonColor: Color,
    val minimizedButtonHintColor: Color,
    val snapLeft: Color,
    val snapRight: Color,
    val snapLeftHint: Color,
    val snapRightHint: Color
)
```

`*HintColor` values are shown on button hover. Base colors are shown at rest.

---

### `VirdinTitleBar`

A standalone composable if you need to embed the title bar outside of `VirdinWindow`:

```kotlin
@Composable
fun VirdinTitleBar(
    modifier: Modifier = Modifier,
    config: VirdinWindowConfig,
    liquidState: LiquidState,
    content: @Composable RowScope.() -> Unit = {}
)
```

---

### `VirdinDraggableRegion`

Wraps any composable to make it a drag handle for the window. Handles dragging, double-click maximize/restore, and snap state integration. Used internally by `VirdinWindow` but available directly if you need a custom title bar layout:

```kotlin
@Composable
fun VirdinDraggableRegion(
    window: ComposeWindow,
    state: WindowState,
    snapState: MutableState<SnapState?>,
    content: @Composable () -> Unit = {}
)
```

---

## Color Palette

`VirdinColors` provides the built-in palette used by the default configurations:

| Name | Value |
|---|---|
| `SolarYellow` | `#FFC82E` |
| `BrightFeatherYellow` | `#FFD84A` |
| `DeepGoldenYellow` | `#E3A91E` |
| `FeatherGray` | `#B4AAB4` |
| `InkBlack` | `#1C1C1C` |
| `SoftCharcoal` | `#2E2E2E` |
| `RustWing` | `#C14A24` |
| `LeafGreen` | `#6F8A5C` |
| `MossGreen` | `#8FA678` |

---

## Package Structure

```
pkg.virdin.window
├── VirdinWindow.kt             # Main composable entry point
├── VirdinTitleBar.kt           # Title bar composable
├── VirdinDraggableRegion.kt    # Drag + snap interaction handler
├── enableSnapWithHint.kt       # AWT snap thread and hint overlay
├── SnapZone.kt                 # Snap zone enum and bounds calculation
├── defaults.kt                 # Default config and button color factories
├── main.kt                     # Demo entry point
├── models/
│   ├── VirdinWindowConfig.kt
│   └── VirdinWindowButtonColors.kt
└── objects/
    ├── enums/
    │   └── ButtonPosition.kt
    └── singletons/
        └── VirdinColors.kt
```

---

## Acknowledgements

The liquid glass rendering used throughout VirdinWindow is powered by the [`liquid`](https://github.com/fletchmckee/liquid) library by [Fletcher McKee](https://github.com/fletchmckee). The frosted refraction, dispersion, and saturation effects on the title bar and window background would not be possible without that work.

---

## License

This project is licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for the full license text.