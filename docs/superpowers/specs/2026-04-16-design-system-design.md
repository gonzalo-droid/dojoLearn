# Design System — :core:ui Implementation Spec

**Date:** 2026-04-16
**Status:** Approved

---

## Overview

Implement the complete DojoLearn Design System in `:core:ui`. All tokens and components use the `DojoLearn*` prefix (coherent with applicationId `com.gondroid.dojolearn`). Fonts loaded via Google Fonts Compose — no bundled `.ttf` files required.

---

## Module: `:core:ui`

**Namespace:** `com.gondroid.dojolearn.core.ui`

**New dependency:** `androidx.compose.ui:ui-text-google-fonts` (via Compose BOM, no explicit version).

---

## File Map

### Theme tokens — `src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/`

| File | Object/Val | Purpose |
|---|---|---|
| `Color.kt` | `object DojoLearnColors` | All color constants + 4 Brush gradients |
| `Type.kt` | `val DmSans`, `val SpaceGrotesk`, `val DojoLearnTypography` | Google Fonts families + Material3 Typography |
| `Shape.kt` | `val DojoLearnShapes` | Material3 Shapes |
| `Dimens.kt` | `object DojoLearnDimens` | Spacing, icon, avatar, layout tokens |
| `Theme.kt` | `fun DojoLearnTheme(content)` | MaterialTheme wrapper |

### Components — `src/main/kotlin/com/gondroid/dojolearn/core/ui/components/`

| File | Composable | Purpose |
|---|---|---|
| `DojoLearnCard.kt` | `DojoLearnCard` | Card with border, hover state, optional top accent line |
| `DojoLearnGradientButton.kt` | `DojoLearnGradientButton` | Gradient-filled button, 52dp height |
| `DojoLearnTextField.kt` | `DojoLearnTextField` | Input with label, leading icon, password toggle, error state |
| `DojoLearnProgressBar.kt` | `DojoLearnProgressBar` | Animated gradient progress bar |
| `DojoLearnTag.kt` | `DojoLearnTag` | Small chip/badge with background tint |
| `DojoLearnErrorBanner.kt` | `DojoLearnErrorBanner` | Error row with warning icon |
| `DojoLearnDividerWithText.kt` | `DojoLearnDividerWithText` | Horizontal divider with centered label |
| `DojoLearnSocialButton.kt` | `DojoLearnSocialButton` | Outlined button with drawable icon |
| `GlowOrb.kt` | `GlowOrb` | Decorative radial gradient orb with blur |

---

## Token Specifications

### `DojoLearnColors`

```
Backgrounds:
  Background         #0F1729
  BackgroundCard     #1A2342
  BackgroundCardHover #1E2A4A
  BackgroundSurface  #141D35

Accent (Indigo/Purple):
  Accent             #6C63FF
  AccentLight        #8B83FF
  AccentSoft         #6C63FF @ 12% alpha
  AccentGlow         #6C63FF @ 30% alpha

Semantic:
  Warm               #FF6B6B   (errors, urgency)
  WarmSoft           #FF6B6B @ 12%
  Success            #4ECDC4   (completed, positive)
  SuccessSoft        #4ECDC4 @ 12%
  Amber              #FFB347   (warnings, highlights)
  AmberSoft          #FFB347 @ 12%

Text:
  TextPrimary        #F0F0F5
  TextSecondary      #8892B0
  TextMuted          #5A6380

Borders:
  Border             White @ 6%
  BorderLight        White @ 10%

Gradients (Brush.linearGradient):
  AccentGradient     #6C63FF → #4158D0
  SuccessGradient    #4ECDC4 → #2C9F97
  WarmGradient       #FF6B6B → #D44040
  AmberGradient      #FFB347 → #D4872E
```

### `DojoLearnTypography`

Font loading: `GoogleFont.Provider` with `com.google.android.gms.fonts` authority.

```
DmSans FontFamily — weights: Normal, Medium, Bold
SpaceGrotesk FontFamily — weights: Medium, Bold

headlineLarge   SpaceGrotesk Bold  32sp / 38sp  TextPrimary
headlineMedium  SpaceGrotesk Bold  24sp / 30sp  TextPrimary
headlineSmall   SpaceGrotesk Bold  20sp / 26sp  TextPrimary
titleLarge      DmSans Bold        18sp / 24sp
titleMedium     DmSans SemiBold    15sp / 21sp
bodyLarge       DmSans Regular     16sp / 24sp  TextSecondary
bodyMedium      DmSans Regular     14sp / 20sp  TextSecondary
bodySmall       DmSans Regular     13sp / 18sp  TextSecondary
labelLarge      DmSans SemiBold    14sp
labelMedium     DmSans Medium      12sp
labelSmall      DmSans Medium      11sp         TextMuted
```

### `DojoLearnShapes`

```
small      RoundedCornerShape(8.dp)   — tags, badges
medium     RoundedCornerShape(14.dp)  — buttons, inputs
large      RoundedCornerShape(20.dp)  — cards, dialogs
extraLarge RoundedCornerShape(28.dp)  — onboarding icons, modals
```

### `DojoLearnDimens`

```
Spacing:
  SpacingXs=4dp  SpacingSm=8dp  SpacingMd=12dp  SpacingLg=16dp
  SpacingXl=20dp SpacingXxl=24dp Spacing3xl=32dp Spacing4xl=48dp

Layout:
  CardPadding=20dp  ScreenPadding=20dp

Icons:
  IconSizeSm=24dp  IconSizeMd=32dp  IconSizeLg=48dp  IconSizeXl=56dp

Avatars:
  AvatarSizeSm=32dp  AvatarSizeMd=44dp  AvatarSizeLg=64dp

Misc:
  ProgressBarHeight=6dp  BottomNavHeight=64dp
```

### `DojoLearnTheme`

Wraps `MaterialTheme` with a `darkColorScheme` that maps:
- `primary` → `DojoLearnColors.Accent`
- `background` → `DojoLearnColors.Background`
- `surface` → `DojoLearnColors.BackgroundCard`
- `onPrimary` / `onBackground` / `onSurface` → `DojoLearnColors.TextPrimary`
- `error` → `DojoLearnColors.Warm`

Passes `DojoLearnTypography` and `DojoLearnShapes`.

---

## Component Specifications

### `DojoLearnCard`
```
Signature: DojoLearnCard(modifier, accentColor: Color?, onClick: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit)
Shape: DojoLearnShapes.large
Container: DojoLearnColors.BackgroundCard (hover: BackgroundCardHover)
Border: 1dp DojoLearnColors.Border
Accent line: 3dp height, Brush.horizontalGradient(accentColor → Transparent), only if accentColor != null
Padding: DojoLearnDimens.CardPadding
Hover: collectIsHoveredAsState() on MutableInteractionSource
```

### `DojoLearnGradientButton`
```
Signature: DojoLearnGradientButton(text, gradient: Brush, onClick, modifier, enabled: Boolean = true)
Height: 52dp  Shape: DojoLearnShapes.medium
Background: gradient Brush (disabled: alpha 0.5f)
Text: DojoLearnTypography.labelLarge, Color.White, SemiBold
Disabled: clickable disabled + alpha 0.5f applied to Box
```

### `DojoLearnTextField`
```
Signature: DojoLearnTextField(value, onValueChange, label, placeholder, keyboardType, isPassword, leadingIcon: ImageVector?, isError, errorMessage: String?)
Base: OutlinedTextField
Colors: background BackgroundCard, border Border/AccentLight (focused), error Warm
Leading icon: tint TextMuted
Trailing icon: if isPassword → visibility toggle (Icons.Rounded.Visibility / VisibilityOff)
Error: AnimatedVisibility below field with errorMessage text in Warm color
Shape: DojoLearnShapes.medium
```

### `DojoLearnProgressBar`
```
Signature: DojoLearnProgressBar(percent: Float, color: Color = DojoLearnColors.Accent, modifier)
Track: BackgroundSurface, height ProgressBarHeight (6dp), RoundedCornerShape(3dp)
Fill: Brush.horizontalGradient(color → color@67%), animated via animateFloatAsState(1200ms FastOutSlowInEasing)
```

### `DojoLearnTag`
```
Signature: DojoLearnTag(text, backgroundColor: Color = AccentSoft, textColor: Color = AccentLight)
Text style: labelSmall + FontWeight.Medium
Background: RoundedCornerShape(6.dp)
Padding: horizontal 10dp, vertical 3dp
```

### `DojoLearnErrorBanner`
```
Signature: DojoLearnErrorBanner(message: String, modifier)
Layout: Row, verticalAlignment CenterVertically, padding 12dp horizontal / 10dp vertical
Background: DojoLearnColors.WarmSoft, RoundedCornerShape(8.dp)
Icon: Icons.Rounded.Warning, tint DojoLearnColors.Warm, size 18dp
Text: bodySmall, color DojoLearnColors.Warm, spacedBy 8dp from icon
```

### `DojoLearnDividerWithText`
```
Signature: DojoLearnDividerWithText(text: String, modifier)
Layout: Row — HorizontalDivider(weight 1f) + Text(padding horizontal 12dp) + HorizontalDivider(weight 1f)
Text style: labelSmall, color TextMuted
Divider color: Border
```

### `DojoLearnSocialButton`
```
Signature: DojoLearnSocialButton(text: String, @DrawableRes icon: Int, onClick, modifier)
Base: OutlinedButton
Border: 1dp BorderLight
Background: transparent
Content: Image(icon, 20dp) + Spacer(8dp) + Text(labelMedium, TextSecondary)
Height: 48dp  Shape: DojoLearnShapes.medium
```

### `GlowOrb`
```
Signature: GlowOrb(color: Color, size: Dp, offsetX: Dp, offsetY: Dp, alpha: Float = 0.08f)
Box with: Modifier.offset(offsetX, offsetY).size(size)
Background: Brush.radialGradient(color@alpha → Transparent), shape CircleShape
Blur: Modifier.blur(40.dp)
```

---

## Previews

Every component file includes a `@Preview` composable that:
- Uses `@Preview(showBackground = true, backgroundColor = 0xFF0F1729)`
- Wraps content in `DojoLearnTheme`
- Shows a realistic usage example

---

## `build.gradle.kts` changes for `:core:ui`

Add to `dependencies`:
```kotlin
implementation(libs.compose.ui.text.google.fonts)
```

Add to `libs.versions.toml` `[libraries]`:
```toml
compose-ui-text-google-fonts = { group = "androidx.compose.ui", name = "ui-text-google-fonts" }
```

---

## Out of Scope

- `StaggeredItem` animation helper (listed in design doc §6, not requested in this task)
- Bottom navigation component (design doc §8)
- Screen-level composables (Login, Onboarding, etc.)
- Any feature-specific components
