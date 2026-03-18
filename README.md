# VirdinWindow

A custom Compose Desktop window library built for the **Virdin Linux desktop environment**. VirdinWindow replaces the native window frame with a fully composable, themeable window shell featuring liquid glass visuals, intelligent edge snapping, and a flexible title bar decoration system.

---
[![](https://jitpack.io/v/OShane-McKenzie/virdin-window.svg)](https://jitpack.io/#OShane-McKenzie/virdin-window)
---
## Features

- **Liquid glass rendering** via `io.github.fletchmckee.liquid` on both the title bar and window background
- **Edge snap with zone hints** - drag a window to any screen edge or corner to snap it to one of 7 predefined zones, with a translucent overlay hint rendered in real time
- **Snap button controls** in the title bar for instant left/right snapping without dragging
- **Drag-to-restore** from snapped or maximized states, with proportional cursor offset preservation
- **Double-click to maximize/restore** directly on the title bar
- **5 button layout positions** covering grouped and separated close/maximize/minimize arrangements
- **Fully serializable config** - `VirdinWindowConfig` is `@Serializable`, making user preference persistence straightforward
- **Transparent, undecorated window** with configurable corner roundness and border color
- **Minimum size enforcement** via a component listener attached at window creation
- **Virdin GUI components** - a full set of themed, animated UI controls built on the Virdin color palette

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
    implementation("com.github.OShane-McKenzie:virdin-window:1.0.1-ALPHA")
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

## GUI Components

### `VirdinButton`

A filled, elevated button. Background and elevation animate on hover and press.

```kotlin
@Composable
fun VirdinButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = VirdinComponentColors.CrownGold,
    contentColor: Color = VirdinComponentColors.InkBlack,
    content: @Composable () -> Unit
)
```

---

### `VirdinTextButton`

A text-only button with no background at rest. Shows a translucent tinted fill on hover.

```kotlin
@Composable
fun VirdinTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = VirdinComponentColors.CrownGold,
    content: @Composable () -> Unit
)
```

---

### `VirdinFloatingActionButton`

A circular action button with elevation. Accepts any `ImageVector` icon and a configurable size.

```kotlin
@Composable
fun VirdinFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.Add,
    contentDescription: String = "Action",
    containerColor: Color = VirdinComponentColors.CrownGold,
    contentColor: Color = VirdinComponentColors.InkBlack,
    size: Dp = 56.dp
)
```

---

### `VirdinTextField`

A filled text field with rounded top corners and an animated bottom indicator line. The indicator is 1dp at rest and grows to 2dp on focus.

```kotlin
@Composable
fun VirdinTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textColor: Color = VirdinComponentColors.InkBlack,
    placeholderColor: Color = VirdinComponentColors.WingGray,
    backgroundColor: Color = VirdinComponentColors.OffWhite,
    focusedIndicatorColor: Color = VirdinComponentColors.CrownGold,
    unfocusedIndicatorColor: Color = VirdinComponentColors.FeatherGrayDark
)
```

---

### `VirdinOutlinedTextField`

A compact outlined text field with a filled background and minimal inner padding. Border animates from 1dp to 2dp on focus.

```kotlin
@Composable
fun VirdinOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textColor: Color = VirdinComponentColors.InkBlack,
    placeholderColor: Color = VirdinComponentColors.WingGray,
    backgroundColor: Color = VirdinComponentColors.OffWhite,
    focusedBorderColor: Color = VirdinComponentColors.CrownGold,
    unfocusedBorderColor: Color = VirdinComponentColors.FeatherGrayDark
)
```

---

### `VirdinCheckbox`

A checkbox with an optional inline label. Supports custom checked and checkmark colors.

```kotlin
@Composable
fun VirdinCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedColor: Color = VirdinComponentColors.CrownGold,
    uncheckedBorderColor: Color = VirdinComponentColors.WingGray,
    checkmarkColor: Color = VirdinComponentColors.InkBlack,
    label: String = "",
    labelColor: Color = VirdinComponentColors.InkBlack
)
```

---

### `VirdinRadioButton`

A radio button with an optional inline label. Manage selection externally by tracking a selected index or value and passing `selected = yourIndex == thisIndex` per button.

```kotlin
@Composable
fun VirdinRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedColor: Color = VirdinComponentColors.CrownGold,
    unselectedBorderColor: Color = VirdinComponentColors.WingGray,
    label: String = "",
    labelColor: Color = VirdinComponentColors.InkBlack
)
```

---

## Color Palette

### `VirdinColors`

The core palette used by the window chrome and default configurations:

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

### `VirdinComponentColors`

An extended palette used by the GUI components, drawn from the plumage and habitat of the Verdin bird:

| Name | Value | Note |
|---|---|---|
| `CrownGold` | `#F5B800` | Verdin's vivid yellow crown -- primary accent |
| `WarmStraw` | `#F0D080` | Pale yellow hover/disabled tint |
| `SolarYellow` | `#FFC82E` | |
| `BrightFeatherYellow` | `#FFD84A` | |
| `DeepGoldenYellow` | `#E3A91E` | |
| `WingGray` | `#8A8A96` | Verdin wing tone |
| `DoveGray` | `#D4D0D4` | Soft surface gray |
| `FeatherGray` | `#B4AAB4` | |
| `FeatherGrayLight` | `#C8BEBE` | |
| `FeatherGrayLight2` | `#E1E1E1` | |
| `FeatherGrayDark` | `#AAA0AA` | |
| `PureBlack` | `#000000` | |
| `PureWhite` | `#FFFFFF` | |
| `InkBlack` | `#1C1C1C` | |
| `SoftCharcoal` | `#2E2E2E` | |
| `OffWhite` | `#F7F5F0` | Warm white, Verdin belly |
| `GhostWhite` | `#F0EFF4` | |
| `OliveWing` | `#7A8B50` | Verdin olive-green back |
| `SageGreen` | `#A3B890` | Muted sage |
| `FernGreen` | `#5A7A45` | Deeper foliage green |
| `CactusGreen` | `#4E6B3C` | Desert scrub, Verdin habitat |
| `LeafGreen` | `#6F8A5C` | |
| `MossGreen` | `#8FA678` | |
| `BranchBrown` | `#6B4A2A` | |
| `BarkBrown` | `#8B6340` | Dry branch tone |
| `DustBrown` | `#B89870` | Desert dust |
| `ChestnutFlank` | `#9E5A38` | Verdin chestnut flank patch |
| `RustWing` | `#C14A24` | |
| `TerracottaRed` | `#B85C3A` | |
| `DesertSkyBlue` | `#7AABCC` | Clear desert sky |
| `HazeBlue` | `#ADC8DC` | Hazy horizon |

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
        ├── VirdinColors.kt
        └── VirdinComponentColors.kt
pkg.virdin.gui
├── VirdinButton.kt
├── VirdinTextButton.kt
├── VirdinFloatingActionButton.kt
├── VirdinTextField.kt
├── VirdinOutlinedTextField.kt
├── VirdinCheckbox.kt
└── VirdinRadioButton.kt
```

---

## Acknowledgements

The liquid glass rendering used throughout VirdinWindow is powered by the [`liquid`](https://github.com/fletchmckee/liquid) library by [Fletcher McKee](https://github.com/fletchmckee). The frosted refraction, dispersion, and saturation effects on the title bar and window background would not be possible without that work.

---

## License

This project is licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for the full license text.