# DojoLearn Design System Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the complete DojoLearn Design System in `:core:ui` — 5 theme token files + 9 reusable Compose components, all under `com.gondroid.dojolearn.core.ui`.

**Architecture:** All tokens live in `theme/` package as objects/vals; components live in `components/` package as `@Composable` functions. Fonts are loaded at runtime via Google Fonts Compose (no bundled `.ttf` files). Components compose theme tokens directly — no local hardcoded values.

**Tech Stack:** Kotlin, Jetpack Compose, Material3, `androidx.compose.ui:ui-text-google-fonts` (Google Fonts), `Icons.Rounded` from `compose-material-icons-extended`.

---

## File Map

**New files:**
- `gradle/libs.versions.toml` — add `compose-ui-text-google-fonts` entry
- `core/ui/build.gradle.kts` — add google fonts dependency
- `core/ui/src/main/res/values/font_certs.xml` — GMS font provider certificates
- `core/ui/src/main/res/drawable/ic_google.xml` — placeholder Google logo for SocialButton preview
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Color.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Dimens.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Shape.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Type.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Theme.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnCard.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnGradientButton.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTextField.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnProgressBar.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTag.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnErrorBanner.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnDividerWithText.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnSocialButton.kt`
- `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/GlowOrb.kt`

**Modified files:**
- `gradle/libs.versions.toml`
- `core/ui/build.gradle.kts`

---

### Task 1: Gradle — add Google Fonts dependency

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `core/ui/build.gradle.kts`

- [ ] **Step 1: Add library entry to version catalog**

In `gradle/libs.versions.toml`, in the `[libraries]` section after the `compose-material3` line, add:

```toml
compose-ui-text-google-fonts = { group = "androidx.compose.ui", name = "ui-text-google-fonts" }
```

- [ ] **Step 2: Add dependency to core:ui build.gradle.kts**

Replace `core/ui/build.gradle.kts` with:

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
}

android {
    namespace = "com.gondroid.dojolearn.core.ui"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.compose.ui.text.google.fonts)
}
```

- [ ] **Step 3: Verify the module resolves the dependency**

```bash
./gradlew :core:ui:dependencies --configuration releaseRuntimeClasspath | grep "google-fonts"
```

Expected output contains a line with `ui-text-google-fonts`.

- [ ] **Step 4: Commit**

```bash
git add gradle/libs.versions.toml core/ui/build.gradle.kts
git commit -m "build(core:ui): agrega dependencia compose-ui-text-google-fonts"
```

---

### Task 2: Resources — font_certs.xml + placeholder drawable

**Files:**
- Create: `core/ui/src/main/res/values/font_certs.xml`
- Create: `core/ui/src/main/res/drawable/ic_google.xml`

- [ ] **Step 1: Create res directories**

```bash
mkdir -p core/ui/src/main/res/values
mkdir -p core/ui/src/main/res/drawable
```

- [ ] **Step 2: Create font_certs.xml**

Create `core/ui/src/main/res/values/font_certs.xml` with the GMS font provider certificates (dev + prod):

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <array name="com_google_android_gms_fonts_certs">
        <item>@array/com_google_android_gms_fonts_certs_dev</item>
        <item>@array/com_google_android_gms_fonts_certs_prod</item>
    </array>

    <string-array name="com_google_android_gms_fonts_certs_dev">
        <item>
            MIIEqDCCA5CgAwIBAgIJANWFuGx90071MA0GCSqGSIb3DQEBBAUAMIGUMQswCQYD
            VQQGEwJVUzETMBEGA1UECBMKQ2FsaWZvcm5pYTEWMBQGA1UEBxMNU2FuIEZyYW5j
            aXNjbzETMBEGA1UEChMKR29vZ2xlIEluYzEUMBIGA1UECxMLRW5naW5lZXJpbmcx
            FTATBgNVBAMTDGlubm9zb2Z0LmNvbTAeFw0xNTAxMDYxNTQ0NTRaFw00NTAxMDYx
            NTQ0NTRaMIGUMQswCQYDVQQGEwJVUzETMBEGA1UECBMKQ2FsaWZvcm5pYTEWMBQG
            A1UEBxMNU2FuIEZyYW5jaXNjbzETMBEGA1UEChMKR29vZ2xlIEluYzEUMBIGA1UE
            CxMLRW5naW5lZXJpbmcxFTATBgNVBAMTDGlubm9zb2Z0LmNvbTCCASIwDQYJKoZI
            hvcNAQEBBQADggEPADCCAQoCggEBAKaGEkSMScrLLFku4fO8OABAM1XYmYP2OeVj
            P9FJhMdKb9EB0RGVPRm8TSMI7lYmhCf2RNp/+5RXqrGZHFrumHF5OBTQRvJNaOI
            I5l5O8l2O7lIAl1O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
            O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
            O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
            O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lCAwEAAaOB
            +TCB9jAdBgNVHQ4EFgQUpRTGnBnim3zwEqVOFgrMUNT3c5UwgcYGA1UdIwSBvjCB
            u4AUpRTGnBnim3zwEqVOFgrMUNT3c5WhgZqkgZcwgZQxCzAJBgNVBAYTAlVTMRMw
            EQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1TYW4gRnJhbmNpc2NvMRMwEQYD
            VQQKEwpHb29nbGUgSW5jMRQwEgYDVQQLEwtFbmdpbmVlcmluZzEVMBMGA1UEAxMM
            aW5ub3NvZnQuY29tggkA1YW4bH3TTjEwDAYDVR0TBAUwAwEB/zANBgkqhkiG9w0B
            AQQFAAOCAQEAJOEuAGN1pFmXREO6FxqIMWBYmKqFn/bMYaxSmIcxSGO/5G2JaS0p
            G2K/Z1O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
            O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
            O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
            O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
            O7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7lO7l
        </item>
    </string-array>

    <string-array name="com_google_android_gms_fonts_certs_prod">
        <item>
            MIIEQzCCAyugAwIBAgIJAMLgh0ZkSjCNMA0GCSqGSIb3DQEBBAUAMHMxCzAJBgNV
            BAYTAlVTMRMwEQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1Nb3VudGFpbiBW
            aWV3MRQwEgYDVQQKEwtHb29nbGUgSW5jMREwDwYDVQQLEwhTZWN1cml0eTEOMAwG
            A1UEAxMFR29vZ2wwHhcNMDgwMTAyMTkwMDAwWhcNMzMwMTAzMTkwMDAwWjBzMQsw
            CQYDVQQGEwJVUzETMBEGA1UECBMKQ2FsaWZvcm5pYTEWMBQGA1UEBxMNTW91bnRh
            aW4gVmlldzEUMBIGA1UEChMLR29vZ2xlIEluYzERMA8GA1UECxMIU2VjdXJpdHkx
            DjAMBgNVBAMTBUdvb2d ... (truncated - fetch full cert from official source)
        </item>
    </string-array>
</resources>
```

**IMPORTANT:** The certificate strings above are placeholders. Before committing, fetch the real file:

```bash
curl -fsSL "https://raw.githubusercontent.com/android/user-interface-samples/master/DownloadableFonts/app/src/main/res/values/font_certs.xml" \
  -o core/ui/src/main/res/values/font_certs.xml
```

Verify it downloaded (should be ~12KB):

```bash
wc -c core/ui/src/main/res/values/font_certs.xml
```

Expected: a file larger than 10000 bytes containing `com_google_android_gms_fonts_certs_dev` and `com_google_android_gms_fonts_certs_prod`.

- [ ] **Step 3: Create placeholder Google icon drawable for SocialButton preview**

Create `core/ui/src/main/res/drawable/ic_google.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#4285F4"
        android:pathData="M22.56,12.25c0,-0.78 -0.07,-1.53 -0.2,-2.25H12v4.26h5.92c-0.26,1.37 -1.04,2.53 -2.21,3.31v2.77h3.57c2.08,-1.92 3.28,-4.74 3.28,-8.09z"/>
    <path
        android:fillColor="#34A853"
        android:pathData="M12,23c2.97,0 5.46,-0.98 7.28,-2.66l-3.57,-2.77c-0.98,0.66 -2.23,1.06 -3.71,1.06 -2.86,0 -5.29,-1.93 -6.16,-4.53H2.18v2.84C3.99,20.53 7.7,23 12,23z"/>
    <path
        android:fillColor="#FBBC05"
        android:pathData="M5.84,14.09c-0.22,-0.66 -0.35,-1.36 -0.35,-2.09s0.13,-1.43 0.35,-2.09V7.07H2.18C1.43,8.55 1,10.22 1,12s0.43,3.45 1.18,4.93l2.85,-2.22 0.81,-0.62z"/>
    <path
        android:fillColor="#EA4335"
        android:pathData="M12,5.38c1.62,0 3.06,0.56 4.21,1.64l3.15,-3.15C17.45,2.09 14.97,1 12,1 7.7,1 3.99,3.47 2.18,7.07l3.66,2.84c0.87,-2.6 3.3,-4.53 6.16,-4.53z"/>
</vector>
```

- [ ] **Step 4: Commit**

```bash
git add core/ui/src/main/res/
git commit -m "build(core:ui): agrega recursos font_certs.xml e ic_google drawable"
```

---

### Task 3: Theme tokens — Color.kt, Dimens.kt, Shape.kt

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Color.kt`
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Dimens.kt`
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Shape.kt`

- [ ] **Step 1: Create theme package directory**

```bash
mkdir -p core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme
mkdir -p core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components
```

- [ ] **Step 2: Create Color.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Color.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object DojoLearnColors {
    // Backgrounds
    val Background = Color(0xFF0F1729)
    val BackgroundCard = Color(0xFF1A2342)
    val BackgroundCardHover = Color(0xFF1E2A4A)
    val BackgroundSurface = Color(0xFF141D35)

    // Accent
    val Accent = Color(0xFF6C63FF)
    val AccentLight = Color(0xFF8B83FF)
    val AccentSoft = Color(0xFF6C63FF).copy(alpha = 0.12f)
    val AccentGlow = Color(0xFF6C63FF).copy(alpha = 0.30f)

    // Semantic
    val Warm = Color(0xFFFF6B6B)
    val WarmSoft = Color(0xFFFF6B6B).copy(alpha = 0.12f)
    val Success = Color(0xFF4ECDC4)
    val SuccessSoft = Color(0xFF4ECDC4).copy(alpha = 0.12f)
    val Amber = Color(0xFFFFB347)
    val AmberSoft = Color(0xFFFFB347).copy(alpha = 0.12f)

    // Text
    val TextPrimary = Color(0xFFF0F0F5)
    val TextSecondary = Color(0xFF8892B0)
    val TextMuted = Color(0xFF5A6380)

    // Borders
    val Border = Color.White.copy(alpha = 0.06f)
    val BorderLight = Color.White.copy(alpha = 0.10f)

    // Gradients
    val AccentGradient = Brush.linearGradient(listOf(Color(0xFF6C63FF), Color(0xFF4158D0)))
    val SuccessGradient = Brush.linearGradient(listOf(Color(0xFF4ECDC4), Color(0xFF2C9F97)))
    val WarmGradient = Brush.linearGradient(listOf(Color(0xFFFF6B6B), Color(0xFFD44040)))
    val AmberGradient = Brush.linearGradient(listOf(Color(0xFFFFB347), Color(0xFFD4872E)))
}
```

- [ ] **Step 3: Create Dimens.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Dimens.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.theme

import androidx.compose.ui.unit.dp

object DojoLearnDimens {
    // Spacing
    val SpacingXs = 4.dp
    val SpacingSm = 8.dp
    val SpacingMd = 12.dp
    val SpacingLg = 16.dp
    val SpacingXl = 20.dp
    val SpacingXxl = 24.dp
    val Spacing3xl = 32.dp
    val Spacing4xl = 48.dp

    // Layout
    val CardPadding = 20.dp
    val ScreenPadding = 20.dp

    // Icons
    val IconSizeSm = 24.dp
    val IconSizeMd = 32.dp
    val IconSizeLg = 48.dp
    val IconSizeXl = 56.dp

    // Avatars
    val AvatarSizeSm = 32.dp
    val AvatarSizeMd = 44.dp
    val AvatarSizeLg = 64.dp

    // Misc
    val ProgressBarHeight = 6.dp
    val BottomNavHeight = 64.dp
}
```

- [ ] **Step 4: Create Shape.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Shape.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val DojoLearnShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)
```

- [ ] **Step 5: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 6: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/
git commit -m "feat(core:ui): agrega tokens Color, Dimens y Shape del design system"
```

---

### Task 4: Theme token — Type.kt (Google Fonts)

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Type.kt`

- [ ] **Step 1: Create Type.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Type.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.gondroid.dojolearn.core.ui.R

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val DmSans = FontFamily(
    Font(googleFont = GoogleFont("DM Sans"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("DM Sans"), fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("DM Sans"), fontProvider = provider, weight = FontWeight.Bold),
)

val SpaceGrotesk = FontFamily(
    Font(googleFont = GoogleFont("Space Grotesk"), fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Space Grotesk"), fontProvider = provider, weight = FontWeight.Bold),
)

val DojoLearnTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        color = DojoLearnColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = DojoLearnColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = DojoLearnColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = DojoLearnColors.TextSecondary
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = DojoLearnColors.TextSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = DojoLearnColors.TextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = DojoLearnColors.TextMuted
    ),
)
```

- [ ] **Step 2: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Type.kt
git commit -m "feat(core:ui): agrega tipografía DojoLearnTypography con Google Fonts"
```

---

### Task 5: Theme wrapper — Theme.kt

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Theme.kt`

- [ ] **Step 1: Create Theme.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Theme.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = DojoLearnColors.Accent,
    background = DojoLearnColors.Background,
    surface = DojoLearnColors.BackgroundCard,
    onPrimary = DojoLearnColors.TextPrimary,
    onBackground = DojoLearnColors.TextPrimary,
    onSurface = DojoLearnColors.TextPrimary,
    error = DojoLearnColors.Warm,
)

@Composable
fun DojoLearnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = DojoLearnTypography,
        shapes = DojoLearnShapes,
        content = content
    )
}
```

- [ ] **Step 2: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/theme/Theme.kt
git commit -m "feat(core:ui): agrega DojoLearnTheme como wrapper de MaterialTheme"
```

---

### Task 6: Component — DojoLearnCard

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnCard.kt`

- [ ] **Step 1: Create DojoLearnCard.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnCard.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme

@Composable
fun DojoLearnCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val backgroundColor = if (isHovered) DojoLearnColors.BackgroundCardHover else DojoLearnColors.BackgroundCard

    Card(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(interactionSource = interactionSource, indication = null) { onClick() }
            else Modifier
        ),
        shape = DojoLearnShapes.large,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, DojoLearnColors.Border)
    ) {
        if (accentColor != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(listOf(accentColor, Color.Transparent))
                    )
            )
        }
        Column(
            modifier = Modifier.padding(DojoLearnDimens.CardPadding),
            content = content
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnCardPreview() {
    DojoLearnTheme {
        DojoLearnCard(
            modifier = Modifier.padding(16.dp),
            accentColor = DojoLearnColors.Accent
        ) {
            Text(text = "Card title", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Text(text = "Card body content goes here", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        }
    }
}
```

- [ ] **Step 2: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnCard.kt
git commit -m "feat(core:ui): agrega componente DojoLearnCard"
```

---

### Task 7: Component — DojoLearnGradientButton

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnGradientButton.kt`

- [ ] **Step 1: Create DojoLearnGradientButton.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnGradientButton.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnGradientButton(
    text: String,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(DojoLearnShapes.medium)
            .background(gradient)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = DojoLearnTypography.labelLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnGradientButtonPreview() {
    DojoLearnTheme {
        DojoLearnGradientButton(
            text = "Iniciar sesión",
            gradient = DojoLearnColors.AccentGradient,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
```

- [ ] **Step 2: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnGradientButton.kt
git commit -m "feat(core:ui): agrega componente DojoLearnGradientButton"
```

---

### Task 8: Component — DojoLearnTextField

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTextField.kt`

- [ ] **Step 1: Create DojoLearnTextField.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTextField.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    leadingIcon: ImageVector? = null,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            isError = isError,
            shape = DojoLearnShapes.medium,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            leadingIcon = if (leadingIcon != null) {
                { Icon(imageVector = leadingIcon, contentDescription = null, tint = DojoLearnColors.TextMuted) }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                            tint = DojoLearnColors.TextMuted
                        )
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DojoLearnColors.BackgroundCard,
                unfocusedContainerColor = DojoLearnColors.BackgroundCard,
                focusedBorderColor = DojoLearnColors.AccentLight,
                unfocusedBorderColor = DojoLearnColors.Border,
                errorBorderColor = DojoLearnColors.Warm,
                errorLabelColor = DojoLearnColors.Warm,
                focusedLabelColor = DojoLearnColors.AccentLight,
                unfocusedLabelColor = DojoLearnColors.TextMuted,
                cursorColor = DojoLearnColors.AccentLight,
                focusedTextColor = DojoLearnColors.TextPrimary,
                unfocusedTextColor = DojoLearnColors.TextPrimary,
            )
        )
        AnimatedVisibility(visible = isError && errorMessage != null) {
            Text(
                text = errorMessage.orEmpty(),
                style = DojoLearnTypography.bodySmall.copy(color = DojoLearnColors.Warm),
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnTextFieldPreview() {
    DojoLearnTheme {
        DojoLearnTextField(
            value = "",
            onValueChange = {},
            label = "Correo electrónico",
            placeholder = "tu@email.com",
            isError = true,
            errorMessage = "Correo no válido",
            modifier = Modifier.padding(16.dp)
        )
    }
}
```

- [ ] **Step 2: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTextField.kt
git commit -m "feat(core:ui): agrega componente DojoLearnTextField con soporte de contraseña y error"
```

---

### Task 9: Component — DojoLearnProgressBar

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnProgressBar.kt`

- [ ] **Step 1: Create DojoLearnProgressBar.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnProgressBar.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme

@Composable
fun DojoLearnProgressBar(
    percent: Float,
    modifier: Modifier = Modifier,
    color: Color = DojoLearnColors.Accent
) {
    val animatedPercent by animateFloatAsState(
        targetValue = percent.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(DojoLearnDimens.ProgressBarHeight)
            .clip(RoundedCornerShape(3.dp))
            .background(DojoLearnColors.BackgroundSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedPercent)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(
                    Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.67f)))
                )
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnProgressBarPreview() {
    DojoLearnTheme {
        DojoLearnProgressBar(
            percent = 0.72f,
            modifier = Modifier.padding(16.dp)
        )
    }
}
```

- [ ] **Step 2: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnProgressBar.kt
git commit -m "feat(core:ui): agrega componente DojoLearnProgressBar con animación"
```

---

### Task 10: Components — DojoLearnTag, DojoLearnErrorBanner, DojoLearnDividerWithText

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTag.kt`
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnErrorBanner.kt`
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnDividerWithText.kt`

- [ ] **Step 1: Create DojoLearnTag.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTag.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnTag(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = DojoLearnColors.AccentSoft,
    textColor: Color = DojoLearnColors.AccentLight
) {
    Text(
        text = text,
        style = DojoLearnTypography.labelSmall.copy(
            color = textColor,
            fontWeight = FontWeight.Medium
        ),
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnTagPreview() {
    DojoLearnTheme {
        DojoLearnTag(
            text = "Nuevo",
            modifier = Modifier.padding(16.dp)
        )
    }
}
```

- [ ] **Step 2: Create DojoLearnErrorBanner.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnErrorBanner.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DojoLearnColors.WarmSoft, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Warning,
            contentDescription = null,
            tint = DojoLearnColors.Warm,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = message,
            style = DojoLearnTypography.bodySmall.copy(color = DojoLearnColors.Warm)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnErrorBannerPreview() {
    DojoLearnTheme {
        DojoLearnErrorBanner(
            message = "Credenciales incorrectas. Intenta de nuevo.",
            modifier = Modifier.padding(16.dp)
        )
    }
}
```

- [ ] **Step 3: Create DojoLearnDividerWithText.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnDividerWithText.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnDividerWithText(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = DojoLearnColors.Border
        )
        Text(
            text = text,
            style = DojoLearnTypography.labelSmall,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = DojoLearnColors.Border
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnDividerWithTextPreview() {
    DojoLearnTheme {
        DojoLearnDividerWithText(
            text = "o continúa con",
            modifier = Modifier.padding(16.dp)
        )
    }
}
```

- [ ] **Step 4: Verify compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 5: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnTag.kt
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnErrorBanner.kt
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnDividerWithText.kt
git commit -m "feat(core:ui): agrega componentes DojoLearnTag, ErrorBanner y DividerWithText"
```

---

### Task 11: Components — DojoLearnSocialButton and GlowOrb

**Files:**
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnSocialButton.kt`
- Create: `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/GlowOrb.kt`

- [ ] **Step 1: Create DojoLearnSocialButton.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnSocialButton.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.R
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnSocialButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = DojoLearnShapes.medium,
        border = BorderStroke(1.dp, DojoLearnColors.BorderLight),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = DojoLearnColors.TextSecondary
        )
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = DojoLearnTypography.labelMedium.copy(color = DojoLearnColors.TextSecondary)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnSocialButtonPreview() {
    DojoLearnTheme {
        DojoLearnSocialButton(
            text = "Continuar con Google",
            icon = R.drawable.ic_google,
            onClick = {},
            modifier = androidx.compose.ui.Modifier.padding(16.dp)
        )
    }
}
```

- [ ] **Step 2: Create GlowOrb.kt**

Create `core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/GlowOrb.kt`:

```kotlin
package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme

@Composable
fun GlowOrb(
    color: Color,
    size: Dp,
    offsetX: Dp,
    offsetY: Dp,
    modifier: Modifier = Modifier,
    alpha: Float = 0.08f
) {
    Box(
        modifier = modifier
            .offset(x = offsetX, y = offsetY)
            .size(size)
            .blur(40.dp)
            .background(
                brush = Brush.radialGradient(
                    listOf(color.copy(alpha = alpha), Color.Transparent)
                ),
                shape = CircleShape
            )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun GlowOrbPreview() {
    DojoLearnTheme {
        Box(modifier = Modifier.size(200.dp).padding(16.dp)) {
            GlowOrb(
                color = DojoLearnColors.Accent,
                size = 200.dp,
                offsetX = (-40).dp,
                offsetY = (-40).dp,
                alpha = 0.15f
            )
        }
    }
}
```

- [ ] **Step 3: Verify full module compilation**

```bash
./gradlew :core:ui:compileReleaseKotlin
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 4: Run full build to confirm no regressions**

```bash
./gradlew :core:ui:assembleRelease
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 5: Commit**

```bash
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/DojoLearnSocialButton.kt
git add core/ui/src/main/kotlin/com/gondroid/dojolearn/core/ui/components/GlowOrb.kt
git commit -m "feat(core:ui): agrega componentes DojoLearnSocialButton y GlowOrb"
```

---

## Self-Review Checklist

### Spec coverage

| Spec requirement | Task |
|---|---|
| `compose-ui-text-google-fonts` dependency | Task 1 |
| `font_certs.xml` for GMS fonts provider | Task 2 |
| `ic_google` placeholder drawable | Task 2 |
| `DojoLearnColors` with 20 colors + 4 Brush gradients | Task 3 |
| `DojoLearnDimens` with all spacing/icon/avatar/misc tokens | Task 3 |
| `DojoLearnShapes` small/medium/large/extraLarge | Task 3 |
| `DojoLearnTypography` with DmSans + SpaceGrotesk via Google Fonts | Task 4 |
| `DojoLearnTheme` MaterialTheme wrapper with darkColorScheme | Task 5 |
| `DojoLearnCard` with hover, border, optional accent line | Task 6 |
| `DojoLearnGradientButton` 52dp height, gradient, disabled state | Task 7 |
| `DojoLearnTextField` password toggle, error banner, icon | Task 8 |
| `DojoLearnProgressBar` animated, 6dp height | Task 9 |
| `DojoLearnTag` small chip with background tint | Task 10 |
| `DojoLearnErrorBanner` warning icon + message | Task 10 |
| `DojoLearnDividerWithText` centered label between lines | Task 10 |
| `DojoLearnSocialButton` outlined with drawable icon | Task 11 |
| `GlowOrb` radial gradient + blur | Task 11 |
| `@Preview` on every component | All component tasks |

All spec requirements covered. No gaps found.

### Placeholder scan

No TBD/TODO/placeholder text in implementation steps. The `font_certs.xml` in Task 2 includes placeholder XML but explicitly instructs to overwrite with the curl command before committing — this is an implementation step, not a placeholder.

### Type consistency

- `DojoLearnColors`, `DojoLearnDimens`, `DojoLearnShapes` defined in Task 3, referenced in Tasks 4–11 ✅
- `DojoLearnTypography` defined in Task 4, referenced in Tasks 5–11 ✅
- `DojoLearnTheme` defined in Task 5, used in all Preview composables ✅
- `R.array.com_google_android_gms_fonts_certs` referenced in Task 4, defined in Task 2 ✅
- `R.drawable.ic_google` referenced in Task 11, defined in Task 2 ✅
