# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Development Commands

```bash
./gradlew assemble              # Build debug/release APKs
./gradlew build                 # Full build including unit tests
./gradlew test                  # Run unit tests
./gradlew connectedAndroidTest  # Run instrumented tests (requires device/emulator)
./gradlew lint                  # Run Android lint checks
./gradlew clean                 # Clean build artifacts
```

Run a single test class:
```bash
./gradlew test --tests "com.gondroid.dojolearn.ExampleUnitTest"
```

## Project Configuration

- **Compile/Target SDK**: 36 | **Min SDK**: 24 (Android 7.0+)
- **Kotlin**: 2.2.10 | **Java**: VERSION_11
- **Dependency catalog**: `gradle/libs.versions.toml` (use version aliases, not hardcoded versions)
- Single `:app` module — no library/feature modules yet


## Proyecto
App Android nativa LMS (Learning Management System) para consumo de cursos online.
Stack: Kotlin, Jetpack Compose, Clean Architecture, Hilt, Retrofit, Room, DataStore.

## Reglas de trabajo

### Antes de cualquier cambio
1. **Presenta 2-3 opciones** con pros/contras antes de implementar
2. Espera confirmación explícita del developer antes de escribir código
3. Si la tarea es trivial (typo, import, rename) puedes proceder directo

### Arquitectura obligatoria
- **Clean Architecture 3 capas**: Presentation → Domain → Data
- **Multi-módulo por feature**: cada feature es un módulo Gradle independiente
- **MVVM** en Presentation: ViewModel + StateFlow + Compose
- **Use Cases** en Domain: una clase por operación de negocio
- **Repository pattern**: interfaz en Domain, implementación en Data
- **Hilt** para DI en todos los módulos

### Estructura de módulos
```
:app                    → NavGraph, MainActivity, Hilt Application
:core:network           → Retrofit, OkHttp, interceptors, ApiResult
:core:database          → Room DB, DAOs, cache entities
:core:datastore         → DataStore preferences (tokens, onboarding flag)
:core:ui                → Theme (colors, typography, shapes), componentes base
:core:common            → Extensions, constants, date utils
:feature:auth           → Login (email+Google+Facebook), forgot password, onboarding
:feature:dashboard      → Home, stats, course list tabs
:feature:course         → Detalle, temario, topics, video player, archivos
:feature:profile        → Ver/editar perfil, avatar, pagos
:feature:quiz           → Evaluaciones, toma de quiz, resultados [Pro]
:feature:forum          → Conversaciones, mensajes, responder [Pro]
:feature:certificate    → Elegibilidad, descarga PDF [Pro]
```

### Convenciones de código

#### Naming
- Packages: `com.lmsapp.feature.{feature}.{layer}` (ui, domain, data)
- Screens: `{Feature}Screen.kt` (composable)
- ViewModels: `{Feature}ViewModel.kt`
- Use Cases: `{Accion}{Entidad}UseCase.kt` (ej: `LoginWithEmailUseCase.kt`)
- Repositories: `{Entidad}Repository.kt` (interfaz), `{Entidad}RepositoryImpl.kt`
- API interfaces: `{Feature}Api.kt`
- Response DTOs: `{Entidad}Response.kt` (data layer only)
- Domain entities: `{Entidad}.kt` (sin anotaciones de serialización)

#### Compose
- Un archivo por Screen principal
- Componentes reutilizables en `:core:ui`
- Previews con `@Preview` para cada Screen y componente
- State hoisting: Screen recibe state y lambdas, no el ViewModel directamente
- Side effects con `LaunchedEffect`, `collectAsStateWithLifecycle`

#### Kotlin style
- `data class` para entities y states
- `sealed interface` para UiState y navigation events
- `Result<T>` de kotlin.result para operaciones que pueden fallar
- Extension functions sobre tipos comunes en `:core:common`
- Evitar `!!` — usar `?.let`, `?:`, o `requireNotNull` con mensaje

### Red y datos

#### API
- Base URL configurable via `BuildConfig` (debug vs release)
- Token JWT pasado via `AuthInterceptor` (no manualmente en cada call)
- Response wrapper: `BaseResponse<T>` con `success`, `data`, `message`, `meta`
- `ApiResult<T>` sealed: Success, Error, Loading
- Paginación via `meta.current_page` / `meta.last_page`

#### Mock (fase actual)
- `MockInterceptor` en `src/debug/` — intercepta por método+path, retorna JSON de `assets/mock/`
- Fake login directo sin validación real
- Todos los JSONs mock están en `app/src/main/assets/mock/`
- IDs consistentes entre archivos (ver tabla de relaciones en Mock Strategy doc)

#### Cache
- Room para cursos, subscriptions, topics (offline reading)
- DataStore para tokens, preferences, onboarding flag
- NetworkBoundResource pattern: fetch → cache → emit

### Design System
- **Dark theme** por defecto (background `#0F1729`)
- **Fonts**: DM Sans (body) + Space Grotesk (headings, números)
- **Colors**: Accent `#6C63FF`, Success `#4ECDC4`, Warm `#FF6B6B`, Amber `#FFB347`
- **Shapes**: small 8dp, medium 14dp, large 20dp, extraLarge 28dp
- **Spacing**: xs=4, sm=8, md=12, lg=16, xl=20, xxl=24, 3xl=32, 4xl=48
- **Animations**: staggered entry (120ms delay per item), 500ms fade+slide
- Componentes base en `:core:ui`: LmsCard, LmsGradientButton, LmsTextField, LmsProgressBar, LmsTag, LmsErrorBanner

### Testing
- Unit tests para Use Cases y ViewModels (JUnit 5 + MockK + Turbine)
- No escribir tests hasta que se pida explícitamente
- Cuando se pidan, seguir pattern: Given/When/Then

### Git
- Commits en español
- Formato: `feat(module): descripción corta`
- Branches: `feature/{nombre}`, `fix/{nombre}`, `refactor/{nombre}`

## Contexto del backend

### Modelo de datos clave
- Los cursos se acceden via **subscriptions** (no directamente)
- Topics son **jerárquicos**: módulo (parent) → temas (children con parent_id)
- Los "foros" son **conversations + messages** (no threads anidados)
- Certificados/archivos se acceden por **subscription_id**
- Progreso viene de `POST /courses-advances` con array de course_ids
- El response de auth es `{ token, expired_at }` (no refresh token separado aún)

### Endpoints principales
```
POST /auth/login                    → { email, password }
POST /auth/login-google             → { id_token }
POST /auth/login-facebook           → { access_token }
POST /auth/forgot-password          → { email }
GET  /subscriptions                 → filtros: is_finished, classification, not_in_learning_package
POST /courses-advances              → { course_ids[] } → [{ course_id, percentage }]
GET  /topics_preview/{courseId}      → Topic[] jerárquicos
GET  /conversations                 → filtros: course_id, to_support
GET  /messages/{uuid}               → Message[]
POST /messages                      → { content, ... }
GET  /my-files/{subscriptionId}     → FileItem[]
POST /my-certificates/{subscriptionId} → FileItem (certificado)
GET  /download-file/{hash}/hash     → { file_url }
POST /self-update                   → ProfileRequest → ProfileResponse
GET  /payments                      → Payment[] paginados
```

## Documentos de referencia
- `LMS_App_Plan.md` — Plan de sprints, entities, endpoints, patrones
- `LMS_Design_System.md` — Design tokens, componentes Compose, specs de pantallas
- `LMS_Mock_Data_Strategy.md` — MockInterceptor, JSONs fake, tabla de IDs
## Testing

- Unit tests: `app/src/test/` with JUnit 4
- Instrumented tests: `app/src/androidTest/` with AndroidJUnit4 + Espresso + Compose UI test APIs
