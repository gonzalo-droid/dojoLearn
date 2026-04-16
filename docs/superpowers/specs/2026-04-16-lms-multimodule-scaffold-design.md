# LMS App — Multi-Module Scaffold Design

**Date:** 2026-04-16
**Status:** Approved

---

## Overview

Transform the existing single-module `dojoLearn` project into a production-ready multi-module Android LMS app with convention plugins, a complete version catalog, and an empty source structure ready for feature development.

---

## Project Configuration

| Setting | Value |
|---|---|
| applicationId | `com.gondroid.dojolearn` |
| compileSdk | 35 |
| targetSdk | 35 |
| minSdk | 26 |
| Kotlin | 2.2.10 |
| AGP | 9.1.1 |
| KSP | 2.2.10-1.0.29 |
| Compose BOM | 2025.05.01 |
| Annotation processing | KSP only (no KAPT) |

---

## Module Structure

```
:app
:core:network
:core:database
:core:datastore
:core:ui
:core:common
:feature:auth
:feature:dashboard
:feature:course
:feature:profile
:feature:quiz
:feature:forum
:feature:certificate
```

### Module namespaces

| Module | Namespace |
|---|---|
| `:app` | `com.gondroid.dojolearn` |
| `:core:network` | `com.gondroid.dojolearn.core.network` |
| `:core:database` | `com.gondroid.dojolearn.core.database` |
| `:core:datastore` | `com.gondroid.dojolearn.core.datastore` |
| `:core:ui` | `com.gondroid.dojolearn.core.ui` |
| `:core:common` | `com.gondroid.dojolearn.core.common` |
| `:feature:auth` | `com.gondroid.dojolearn.feature.auth` |
| `:feature:dashboard` | `com.gondroid.dojolearn.feature.dashboard` |
| `:feature:course` | `com.gondroid.dojolearn.feature.course` |
| `:feature:profile` | `com.gondroid.dojolearn.feature.profile` |
| `:feature:quiz` | `com.gondroid.dojolearn.feature.quiz` |
| `:feature:forum` | `com.gondroid.dojolearn.feature.forum` |
| `:feature:certificate` | `com.gondroid.dojolearn.feature.certificate` |

---

## Convention Plugins (build-logic)

Located at `build-logic/convention/src/main/kotlin/`. Implemented as precompiled script plugins via an included build.

### Plugin inventory

| Plugin ID | File | Applies to |
|---|---|---|
| `convention.android.application` | `AndroidApplicationConventionPlugin.kt` | `:app` |
| `convention.android.library` | `AndroidLibraryConventionPlugin.kt` | core + feature modules without Compose |
| `convention.android.library.compose` | `AndroidLibraryComposeConventionPlugin.kt` | modules with Compose UI |
| `convention.android.hilt` | `AndroidHiltConventionPlugin.kt` | any module using Hilt DI |
| `convention.android.room` | `AndroidRoomConventionPlugin.kt` | `:core:database` |

### Plugin responsibilities

**`convention.android.application`**
- Applies: `com.android.application`, `org.jetbrains.kotlin.android`, `org.jetbrains.kotlin.plugin.compose`
- Sets: compileSdk=35, minSdk=26, targetSdk=35, applicationId, jvmTarget=11, buildFeatures.compose=true
- Adds: Compose BOM, core-ktx, activity-compose

**`convention.android.library`**
- Applies: `com.android.library`, `org.jetbrains.kotlin.android`
- Sets: compileSdk=35, minSdk=26, jvmTarget=11
- No Compose, no Hilt

**`convention.android.library.compose`**
- Extends library plugin behavior
- Additionally applies: `org.jetbrains.kotlin.plugin.compose`
- Sets: buildFeatures.compose=true
- Adds: Compose BOM, compose-ui, compose-material3, compose-ui-tooling-preview (debugImplementation: compose-ui-tooling)

**`convention.android.hilt`**
- Applies: `com.google.dagger.hilt.android`, `com.google.devtools.ksp`
- Adds: hilt-android (implementation), hilt-compiler (ksp)

**`convention.android.room`**
- Applies: `com.google.devtools.ksp`
- Adds: room-runtime, room-ktx (implementation), room-compiler (ksp)

### Plugin usage per module

| Module | Plugins |
|---|---|
| `:app` | `convention.android.application` + `convention.android.hilt` |
| `:core:network` | `convention.android.library` + `convention.android.hilt` |
| `:core:database` | `convention.android.library` + `convention.android.hilt` + `convention.android.room` |
| `:core:datastore` | `convention.android.library` |
| `:core:ui` | `convention.android.library.compose` |
| `:core:common` | `convention.android.library` |
| `:feature:*` (all 7) | `convention.android.library.compose` + `convention.android.hilt` |

---

## Version Catalog (`gradle/libs.versions.toml`)

### Versions

```toml
[versions]
agp = "9.1.1"
kotlin = "2.2.10"
ksp = "2.2.10-1.0.29"
composeBom = "2025.05.01"
hilt = "2.56.1"
hiltNavigationCompose = "1.2.0"
retrofit = "2.11.0"
okhttp = "4.12.0"
retrofitKotlinxSerializer = "1.0.0"
room = "2.7.1"
datastore = "1.1.4"
coil = "2.7.0"
navigation = "2.9.0"
lifecycle = "2.10.0"
coroutines = "1.10.2"
kotlinSerialization = "1.8.1"
coreKtx = "1.16.0"
activityCompose = "1.10.1"
junit = "4.13.2"
junitExt = "1.3.0"
espresso = "3.7.0"
```

### Libraries

```toml
[libraries]
# Core
core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }

# Compose BOM
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }

# Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }

# Retrofit + OkHttp + Serialization
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-kotlinx-serialization = { group = "com.jakewharton.retrofit", name = "retrofit2-kotlinx-serialization-converter", version.ref = "retrofitKotlinxSerializer" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinSerialization" }

# Room
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# DataStore
datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# Coil
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }

# Navigation
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }

# Lifecycle
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }

# Coroutines
coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }

# Testing
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitExt" }
espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espresso" }
```

### Plugins

```toml
[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }

# Convention plugins
convention-android-application = { id = "convention.android.application" }
convention-android-library = { id = "convention.android.library" }
convention-android-library-compose = { id = "convention.android.library.compose" }
convention-android-hilt = { id = "convention.android.hilt" }
convention-android-room = { id = "convention.android.room" }
```

---

## Source Structure Per Module

Each module contains only:
- `build.gradle.kts`
- `src/main/AndroidManifest.xml` (minimal, namespace only)
- `src/main/kotlin/com/gondroid/dojolearn/{module}/` (empty package)
- `src/test/kotlin/com/gondroid/dojolearn/{module}/` (empty package)

No feature code is added at this stage.

---

## Files to Create/Modify

### Create
- `build-logic/settings.gradle.kts`
- `build-logic/build.gradle.kts`
- `build-logic/convention/build.gradle.kts`
- `build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/AndroidLibraryComposeConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/AndroidHiltConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/AndroidRoomConventionPlugin.kt`
- `core/network/build.gradle.kts` + source dirs
- `core/database/build.gradle.kts` + source dirs
- `core/datastore/build.gradle.kts` + source dirs
- `core/ui/build.gradle.kts` + source dirs
- `core/common/build.gradle.kts` + source dirs
- `feature/auth/build.gradle.kts` + source dirs
- `feature/dashboard/build.gradle.kts` + source dirs
- `feature/course/build.gradle.kts` + source dirs
- `feature/profile/build.gradle.kts` + source dirs
- `feature/quiz/build.gradle.kts` + source dirs
- `feature/forum/build.gradle.kts` + source dirs
- `feature/certificate/build.gradle.kts` + source dirs

### Modify
- `gradle/libs.versions.toml` — full replacement with new catalog
- `settings.gradle.kts` — add `includeBuild("build-logic")` + all new modules
- `build.gradle.kts` — add missing plugin declarations (hilt, ksp, serialization)
- `app/build.gradle.kts` — migrate to convention plugins

---

## Out of Scope

- Feature code (screens, ViewModels, repositories, etc.)
- MockInterceptor setup
- Room database schema
- Navigation graph
- Theme implementation
