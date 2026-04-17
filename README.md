# DojoLearn

Aplicación Android nativa para consumo de cursos online (LMS — Learning Management System). Permite a los estudiantes acceder a sus cursos, ver temas y videos, rendir evaluaciones, participar en foros y descargar certificados.

---

## Requisitos mínimos

| Parámetro | Valor |
|---|---|
| Android mínimo | Android 8.0 (API 26) |
| Target SDK | 35 |
| Compile SDK | 35 |
| Dispositivo | Teléfono o tablet con mínimo 2 GB RAM |
| Conexión | Requerida para carga inicial; lectura offline parcial con caché |

---

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.2.10 |
| UI | Jetpack Compose + Compose BOM 2025.05.01 |
| Navegación | Navigation Compose 2.9.0 (type-safe routes) |
| DI | Hilt 2.56.1 |
| Red | Retrofit 2.11.0 + OkHttp 4.12.0 + kotlinx.serialization |
| Base de datos local | Room 2.7.1 |
| Preferencias | DataStore 1.1.4 |
| Imágenes | Coil 2.7.0 |
| Async | Coroutines 1.10.2 + Flow |
| Lifecycle | ViewModel + collectAsStateWithLifecycle (Lifecycle 2.10.0) |
| Build | Gradle con Convention Plugins (build-logic) + Version Catalog |
| Testing | JUnit 5 + MockK 1.13.14 + Turbine 1.2.0 |

---

## Arquitectura

El proyecto sigue **Clean Architecture en tres capas** con **MVVM** en la capa de presentación, organizado en módulos Gradle independientes por feature.

```
Presentation  →  Domain  →  Data
   (MVVM)       (UseCases)   (Repository + API + DB)
```

### Estructura de módulos

```
:app                    → NavGraph, MainActivity, Hilt Application
:build-logic            → Convention plugins de Gradle compartidos

:core:network           → Retrofit, OkHttp, AuthInterceptor, MockInterceptor (debug), ApiResult<T>
:core:database          → Room DB, DAOs, entidades de caché
:core:datastore         → DataStore (token JWT, flag de onboarding, preferencias de usuario)
:core:ui                → Design system: colores, tipografía, shapes, dimens, componentes base
:core:common            → Extensions, constantes, utilidades de fecha

:feature:auth           → Splash, Onboarding, Login, Forgot Password
:feature:dashboard      → Home, estadísticas, lista de cursos con pestañas
:feature:course         → Detalle de curso, temario jerárquico, reproductor, archivos
:feature:profile        → Ver/editar perfil, avatar, historial de pagos
:feature:quiz           → Lista de quizzes, instrucciones, toma cronometrada, resultados
:feature:forum          → Lista de conversaciones (curso / soporte), detalle con chat
:feature:certificate    → Elegibilidad, generación y descarga de certificado PDF
```

### Convenciones de capas

- **Data**: `*RepositoryImpl`, `*Api`, `*Response` (DTOs con `@Serializable`)
- **Domain**: `*Repository` (interfaz), `*UseCase` (una clase por operación)
- **Presentation**: `*Route` (con ViewModel), `*Screen` (puro, recibe estado y lambdas)

---

## Funcionalidades

| Módulo | Funcionalidad |
|---|---|
| **Auth** | Login con email/contraseña, Google y Facebook; recuperación de contraseña; onboarding de bienvenida |
| **Dashboard** | Vista general de cursos en progreso / completados / paquetes; estadísticas; acciones rápidas |
| **Course** | Detalle del curso, temario jerárquico (módulo → tema), reproductor de video, descarga de archivos |
| **Profile** | Visualización y edición de datos personales, avatar, historial de pagos |
| **Quiz** | Lista de evaluaciones, instrucciones, timer de cuenta regresiva, selección de respuestas, resultados con puntaje |
| **Forum** | Conversaciones del curso y soporte, mensajes con burbujas de chat, responder mensajes |
| **Certificate** | Verificación de elegibilidad, generación de certificado, descarga y compartir vía Intent |

---

## Design System

Dark theme por defecto. Tokens definidos en `:core:ui`.

| Token | Valor |
|---|---|
| Background | `#0F1729` |
| Accent | `#6C63FF` |
| Success | `#4ECDC4` |
| Warm | `#FF6B6B` |
| Amber | `#FFB347` |
| Tipografía body | DM Sans |
| Tipografía headings | Space Grotesk |
| Shapes | 8 / 14 / 20 / 28 dp |
| Spacing base | 4 / 8 / 12 / 16 / 20 / 24 / 32 / 48 dp |

---

## Configuración local

### Prerrequisitos

- Android Studio Meerkat o superior
- JDK 11
- Android SDK con API 26+

### Clonar y ejecutar

```bash
git clone https://github.com/<org>/dojolearn.git
cd dojolearn
./gradlew assembleDebug
```

### Mock en debug

La variante `debug` incluye un `MockInterceptor` que intercepta las llamadas a la API y devuelve JSONs estáticos desde `app/src/main/assets/mock/`. No se requiere backend para desarrollar.

### Comandos útiles

```bash
./gradlew assembleDebug          # Build de debug
./gradlew installDebug           # Instalar en dispositivo/emulador conectado
./gradlew test                   # Unit tests (JVM)
./gradlew connectedAndroidTest   # Tests instrumentados (requiere dispositivo)
./gradlew lint                   # Lint
./gradlew clean                  # Limpiar build
```

---

## Testing

- **Unit tests**: JUnit 5 + MockK + Turbine — cubren ViewModels y UseCases
- **UI tests**: Compose Test Rule + MockK — cubren flujos de Login, Onboarding y Quiz

Los tests se encuentran en `src/test/` (JVM) y `src/androidTest/` (instrumentados) dentro de cada módulo de feature.

---

## Contribuir

1. Crear rama: `feature/<nombre>`, `fix/<nombre>` o `refactor/<nombre>`
2. Commits en español con formato `feat(módulo): descripción corta`
3. Pull Request con descripción del cambio y pantallas afectadas
