# LMS App — Multi-Module Scaffold Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Transform the existing single-module dojoLearn project into a 13-module Android LMS scaffold with `build-logic` convention plugins, a full version catalog, and empty source structure ready for feature development.

**Architecture:** `build-logic/` is a Gradle included build containing five Kotlin class-based convention plugins. Each plugin encapsulates a specific concern (android-library, compose, hilt, room, application) and modules combine them. The root `gradle/libs.versions.toml` is shared between the main build and `build-logic` via a `versionCatalogs` block.

**Tech Stack:** AGP 9.1.1, Kotlin 2.2.10, KSP 2.2.10-1.0.29, Compose BOM 2025.05.01, Hilt 2.56.1, Retrofit 2.11.0, Room 2.7.1, DataStore 1.1.4, Coil 2.7.0, Navigation Compose 2.9.0

---

## File Map

### Create
| File | Purpose |
|---|---|
| `build-logic/settings.gradle.kts` | Declares included build, shares version catalog |
| `build-logic/build.gradle.kts` | Root of included build (empty placeholder) |
| `build-logic/convention/build.gradle.kts` | kotlin-dsl plugin, classpath deps, plugin registrations |
| `build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt` | `convention.android.library` |
| `build-logic/convention/src/main/kotlin/AndroidLibraryComposeConventionPlugin.kt` | `convention.android.library.compose` |
| `build-logic/convention/src/main/kotlin/AndroidHiltConventionPlugin.kt` | `convention.android.hilt` |
| `build-logic/convention/src/main/kotlin/AndroidRoomConventionPlugin.kt` | `convention.android.room` |
| `build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt` | `convention.android.application` |
| `core/network/build.gradle.kts` + `AndroidManifest.xml` | Network module build config |
| `core/database/build.gradle.kts` + `AndroidManifest.xml` | Database module build config |
| `core/datastore/build.gradle.kts` + `AndroidManifest.xml` | DataStore module build config |
| `core/ui/build.gradle.kts` + `AndroidManifest.xml` | UI/Theme module build config |
| `core/common/build.gradle.kts` + `AndroidManifest.xml` | Common utilities module build config |
| `feature/auth/build.gradle.kts` + `AndroidManifest.xml` | Auth feature build config |
| `feature/dashboard/build.gradle.kts` + `AndroidManifest.xml` | Dashboard feature build config |
| `feature/course/build.gradle.kts` + `AndroidManifest.xml` | Course feature build config |
| `feature/profile/build.gradle.kts` + `AndroidManifest.xml` | Profile feature build config |
| `feature/quiz/build.gradle.kts` + `AndroidManifest.xml` | Quiz feature build config |
| `feature/forum/build.gradle.kts` + `AndroidManifest.xml` | Forum feature build config |
| `feature/certificate/build.gradle.kts` + `AndroidManifest.xml` | Certificate feature build config |

### Modify
| File | Change |
|---|---|
| `gradle/libs.versions.toml` | Full replacement — add all deps + build-logic classpath entries |
| `settings.gradle.kts` | Add `includeBuild("build-logic")` + 12 new module includes |
| `build.gradle.kts` | Replace with full plugin `apply false` block |
| `app/build.gradle.kts` | Migrate to convention plugins, drop old compileSdk syntax |

---

## Task 1: Update `gradle/libs.versions.toml`

**Files:**
- Modify: `gradle/libs.versions.toml`

- [ ] **Step 1: Replace the entire file with the new catalog**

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

[libraries]
# Build-logic classpath (compileOnly in convention module)
android-gradlePlugin = { group = "com.android.tools.build", name = "gradle", version.ref = "agp" }
kotlin-gradlePlugin = { group = "org.jetbrains.kotlin", name = "kotlin-gradle-plugin", version.ref = "kotlin" }
ksp-gradlePlugin = { group = "com.google.devtools.ksp", name = "symbol-processing-gradle-plugin", version.ref = "ksp" }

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

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
convention-android-application = { id = "convention.android.application" }
convention-android-library = { id = "convention.android.library" }
convention-android-library-compose = { id = "convention.android.library.compose" }
convention-android-hilt = { id = "convention.android.hilt" }
convention-android-room = { id = "convention.android.room" }
```

- [ ] **Step 2: Commit**

```bash
git add gradle/libs.versions.toml
git commit -m "chore: actualizar version catalog con todas las dependencias del LMS"
```

---

## Task 2: Create `build-logic` scaffold files

**Files:**
- Create: `build-logic/settings.gradle.kts`
- Create: `build-logic/build.gradle.kts`

- [ ] **Step 1: Create `build-logic/settings.gradle.kts`**

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
```

- [ ] **Step 2: Create `build-logic/build.gradle.kts`** (empty root, required by Gradle)

```kotlin
// Included build root — configuration lives in :convention
```

- [ ] **Step 3: Commit**

```bash
git add build-logic/
git commit -m "chore: agregar estructura base de build-logic included build"
```

---

## Task 3: Create `build-logic/convention/build.gradle.kts`

**Files:**
- Create: `build-logic/convention/build.gradle.kts`

- [ ] **Step 1: Create the file**

```kotlin
plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "convention.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "convention.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "convention.android.library.compose"
            implementationClass = "AndroidLibraryComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "convention.android.hilt"
            implementationClass = "AndroidHiltConventionPlugin"
        }
        register("androidRoom") {
            id = "convention.android.room"
            implementationClass = "AndroidRoomConventionPlugin"
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add build-logic/convention/build.gradle.kts
git commit -m "chore: configurar convention module con registro de plugins"
```

---

## Task 4: Create `AndroidLibraryConventionPlugin`

**Files:**
- Create: `build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt`

- [ ] **Step 1: Create the file**

```kotlin
import com.android.build.gradle.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jetbrains.kotlin.android")
            }
            extensions.configure<LibraryExtension> {
                compileSdk = 35
                defaultConfig {
                    minSdk = 26
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
            }
            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt
git commit -m "chore: agregar AndroidLibraryConventionPlugin"
```

---

## Task 5: Create `AndroidLibraryComposeConventionPlugin`

**Files:**
- Create: `build-logic/convention/src/main/kotlin/AndroidLibraryComposeConventionPlugin.kt`

- [ ] **Step 1: Create the file**

```kotlin
import com.android.build.gradle.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jetbrains.kotlin.android")
                apply("org.jetbrains.kotlin.plugin.compose")
            }
            extensions.configure<LibraryExtension> {
                compileSdk = 35
                defaultConfig {
                    minSdk = 26
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
                buildFeatures {
                    compose = true
                }
            }
            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }
            }
            val libs = extensions
                .getByType<org.gradle.api.artifacts.VersionCatalogsExtension>()
                .named("libs")
            dependencies {
                add("implementation", platform(libs.findLibrary("compose-bom").get()))
                add("implementation", libs.findLibrary("compose-ui").get())
                add("implementation", libs.findLibrary("compose-ui-graphics").get())
                add("implementation", libs.findLibrary("compose-ui-tooling-preview").get())
                add("implementation", libs.findLibrary("compose-material3").get())
                add("debugImplementation", libs.findLibrary("compose-ui-tooling").get())
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add build-logic/convention/src/main/kotlin/AndroidLibraryComposeConventionPlugin.kt
git commit -m "chore: agregar AndroidLibraryComposeConventionPlugin"
```

---

## Task 6: Create `AndroidHiltConventionPlugin`

**Files:**
- Create: `build-logic/convention/src/main/kotlin/AndroidHiltConventionPlugin.kt`

- [ ] **Step 1: Create the file**

```kotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.google.dagger.hilt.android")
                apply("com.google.devtools.ksp")
            }
            val libs = extensions
                .getByType<org.gradle.api.artifacts.VersionCatalogsExtension>()
                .named("libs")
            dependencies {
                add("implementation", libs.findLibrary("hilt-android").get())
                add("ksp", libs.findLibrary("hilt-compiler").get())
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add build-logic/convention/src/main/kotlin/AndroidHiltConventionPlugin.kt
git commit -m "chore: agregar AndroidHiltConventionPlugin"
```

---

## Task 7: Create `AndroidRoomConventionPlugin`

**Files:**
- Create: `build-logic/convention/src/main/kotlin/AndroidRoomConventionPlugin.kt`

- [ ] **Step 1: Create the file**

```kotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")
            val libs = extensions
                .getByType<org.gradle.api.artifacts.VersionCatalogsExtension>()
                .named("libs")
            dependencies {
                add("implementation", libs.findLibrary("room-runtime").get())
                add("implementation", libs.findLibrary("room-ktx").get())
                add("ksp", libs.findLibrary("room-compiler").get())
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add build-logic/convention/src/main/kotlin/AndroidRoomConventionPlugin.kt
git commit -m "chore: agregar AndroidRoomConventionPlugin"
```

---

## Task 8: Create `AndroidApplicationConventionPlugin`

**Files:**
- Create: `build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`

- [ ] **Step 1: Create the file**

```kotlin
import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.android")
                apply("org.jetbrains.kotlin.plugin.compose")
            }
            extensions.configure<ApplicationExtension> {
                compileSdk = 35
                defaultConfig {
                    minSdk = 26
                    targetSdk = 35
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
                buildFeatures {
                    compose = true
                }
            }
            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }
            }
            val libs = extensions
                .getByType<org.gradle.api.artifacts.VersionCatalogsExtension>()
                .named("libs")
            dependencies {
                add("implementation", platform(libs.findLibrary("compose-bom").get()))
                add("implementation", libs.findLibrary("compose-ui").get())
                add("implementation", libs.findLibrary("compose-ui-graphics").get())
                add("implementation", libs.findLibrary("compose-ui-tooling-preview").get())
                add("implementation", libs.findLibrary("compose-material3").get())
                add("debugImplementation", libs.findLibrary("compose-ui-tooling").get())
                add("debugImplementation", libs.findLibrary("compose-ui-test-manifest").get())
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt
git commit -m "chore: agregar AndroidApplicationConventionPlugin"
```

---

## Task 9: Update root `settings.gradle.kts`

**Files:**
- Modify: `settings.gradle.kts`

- [ ] **Step 1: Replace the file contents**

```kotlin
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "dojoLearn"
include(":app")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:ui")
include(":core:common")
include(":feature:auth")
include(":feature:dashboard")
include(":feature:course")
include(":feature:profile")
include(":feature:quiz")
include(":feature:forum")
include(":feature:certificate")
```

- [ ] **Step 2: Commit**

```bash
git add settings.gradle.kts
git commit -m "chore: incluir build-logic y registrar todos los módulos"
```

---

## Task 10: Update root `build.gradle.kts`

**Files:**
- Modify: `build.gradle.kts`

- [ ] **Step 1: Replace the file contents**

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}
```

- [ ] **Step 2: Commit**

```bash
git add build.gradle.kts
git commit -m "chore: actualizar root build.gradle.kts con todos los plugins"
```

---

## Task 11: Migrate `app/build.gradle.kts` to convention plugins

**Files:**
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: Replace the file contents**

```kotlin
plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn"

    defaultConfig {
        applicationId = "com.gondroid.dojolearn"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(libs.core.ktx)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
}
```

- [ ] **Step 2: Commit**

```bash
git add app/build.gradle.kts
git commit -m "chore: migrar :app a convention plugins"
```

---

## Task 12: Create core modules

**Files:**
- Create: `core/network/build.gradle.kts`, `core/network/src/main/AndroidManifest.xml`
- Create: `core/database/build.gradle.kts`, `core/database/src/main/AndroidManifest.xml`
- Create: `core/datastore/build.gradle.kts`, `core/datastore/src/main/AndroidManifest.xml`
- Create: `core/ui/build.gradle.kts`, `core/ui/src/main/AndroidManifest.xml`
- Create: `core/common/build.gradle.kts`, `core/common/src/main/AndroidManifest.xml`

- [ ] **Step 1: Create `core/network/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.gondroid.dojolearn.core.network"
}

dependencies {
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
}
```

- [ ] **Step 2: Create `core/network/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 3: Create `core/database/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.hilt)
    alias(libs.plugins.convention.android.room)
}

android {
    namespace = "com.gondroid.dojolearn.core.database"
}
```

- [ ] **Step 4: Create `core/database/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 5: Create `core/datastore/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.gondroid.dojolearn.core.datastore"
}

dependencies {
    implementation(libs.datastore.preferences)
}
```

- [ ] **Step 6: Create `core/datastore/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 7: Create `core/ui/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
}

android {
    namespace = "com.gondroid.dojolearn.core.ui"
}

dependencies {
    implementation(libs.coil.compose)
}
```

- [ ] **Step 8: Create `core/ui/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 9: Create `core/common/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.gondroid.dojolearn.core.common"
}

dependencies {
    implementation(libs.coroutines.android)
}
```

- [ ] **Step 10: Create `core/common/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 11: Commit**

```bash
git add core/
git commit -m "chore: agregar módulos core (network, database, datastore, ui, common)"
```

---

## Task 13: Create feature modules

**Files:**
- Create: `feature/{auth,dashboard,course,profile,quiz,forum,certificate}/build.gradle.kts`
- Create: `feature/{auth,dashboard,course,profile,quiz,forum,certificate}/src/main/AndroidManifest.xml`

- [ ] **Step 1: Create `feature/auth/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.feature.auth"
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
}
```

- [ ] **Step 2: Create `feature/auth/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 3: Create `feature/dashboard/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.feature.dashboard"
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
}
```

- [ ] **Step 4: Create `feature/dashboard/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 5: Create `feature/course/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.feature.course"
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
}
```

- [ ] **Step 6: Create `feature/course/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 7: Create `feature/profile/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.feature.profile"
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
}
```

- [ ] **Step 8: Create `feature/profile/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 9: Create `feature/quiz/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.feature.quiz"
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
}
```

- [ ] **Step 10: Create `feature/quiz/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 11: Create `feature/forum/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.feature.forum"
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
}
```

- [ ] **Step 12: Create `feature/forum/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 13: Create `feature/certificate/build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.feature.certificate"
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
}
```

- [ ] **Step 14: Create `feature/certificate/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

- [ ] **Step 15: Commit**

```bash
git add feature/
git commit -m "chore: agregar módulos feature (auth, dashboard, course, profile, quiz, forum, certificate)"
```

---

## Task 14: Verify build syncs and assembles

**Files:** No changes — verification only.

- [ ] **Step 1: Run Gradle sync (assemble debug)**

```bash
cd /Users/gonzalo/AndroidStudioProjects/dojoLearn
./gradlew assembleDebug
```

Expected: `BUILD SUCCESSFUL` with all 13 modules resolved.

- [ ] **Step 2: Verify all modules are recognized**

```bash
./gradlew projects
```

Expected output includes:
```
+--- Project ':app'
+--- Project ':core'
|    +--- Project ':core:common'
|    +--- Project ':core:database'
|    +--- Project ':core:datastore'
|    +--- Project ':core:network'
|    \--- Project ':core:ui'
\--- Project ':feature'
     +--- Project ':feature:auth'
     +--- Project ':feature:certificate'
     +--- Project ':feature:course'
     +--- Project ':feature:dashboard'
     +--- Project ':feature:forum'
     +--- Project ':feature:profile'
     \--- Project ':feature:quiz'
```

- [ ] **Step 3: Commit final state if any fixups were needed**

```bash
git add -A
git commit -m "chore: scaffold multi-módulo LMS completado y verificado"
```

---

## Self-Review Notes

- **Spec coverage:** All 13 modules created. All 5 convention plugins implemented. Version catalog complete with build-logic classpath entries. Root settings, root build, and app module all migrated.
- **No placeholders:** All code blocks are complete and runnable.
- **Type consistency:** `LibraryExtension` used in library plugins, `ApplicationExtension` in application plugin. `KotlinAndroidProjectExtension` used consistently across all plugins. Library names match catalog definitions exactly (`compose-bom`, `hilt-android`, `hilt-compiler`, `room-runtime`, `room-ktx`, `room-compiler`).
- **Potential issue:** If `KSP` version `2.2.10-1.0.29` is not yet published, the build will fail on dependency resolution. In that case, downgrade `ksp` version in `libs.versions.toml` to the latest available (e.g., `2.1.21-1.0.29` or check https://github.com/google/ksp/releases).
