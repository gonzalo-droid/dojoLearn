# Changelog

Todos los cambios notables del proyecto se documentan en este archivo.  
Formato basado en [Keep a Changelog](https://keepachangelog.com/es/1.0.0/).  
Este proyecto sigue [Semantic Versioning](https://semver.org/lang/es/).

---

## [1.0.0] — 2026-04-17

Primera versión funcional de DojoLearn. Cubre el ciclo completo de un estudiante: acceso, consumo de contenido, evaluación, participación en foros y obtención del certificado.

### Añadido

#### Infraestructura
- Arquitectura multi-módulo Gradle con Convention Plugins (`build-logic`)
- Version Catalog (`gradle/libs.versions.toml`) como fuente única de dependencias
- `MockInterceptor` en variante `debug` para desarrollo sin backend
- `AuthInterceptor` con token JWT para peticiones autenticadas
- `ApiResult<T>` sealed class (`Loading`, `Success`, `Error`) como wrapper de respuestas
- Room para caché offline de cursos, temas y suscripciones
- DataStore para persistencia de token, flag de onboarding y preferencias de usuario
- Edge-to-edge con manejo de `WindowInsets` en todas las pantallas

#### Módulo `:feature:auth`
- Pantalla de Splash con verificación de sesión activa
- Onboarding de bienvenida (primera ejecución)
- Login con email y contraseña
- Login social con Google y Facebook
- Recuperación de contraseña por email
- Persistencia de token JWT en DataStore encriptado

#### Módulo `:feature:dashboard`
- Vista principal con saludo personalizado y avatar del usuario
- Estadísticas: cursos en progreso, completados, paquetes y certificados
- Acciones rápidas: Continuar, Quizzes, Foros, Certificados, Perfil
- Pestañas con animación: En progreso / Completados / Paquetes
- Tarjetas de curso con progreso individual y color de acento rotativo
- Header fijo con scroll del contenido independiente

#### Módulo `:feature:course`
- Detalle de curso: portada, descripción, docente, stats de alumnos y lecciones
- Temario jerárquico: módulos colapsables → temas individuales
- Reproductor de video (WebView / Intent externo)
- Descarga y visualización de archivos del curso

#### Módulo `:feature:profile`
- Vista de perfil: avatar, nombre, email, plan activo
- Datos personales: teléfono, documento, país, dirección, género, fecha de nacimiento
- Edición de perfil con subida de avatar
- Historial de pagos paginado
- Botón de volver desde el header con gradiente

#### Módulo `:feature:quiz`
- Lista de evaluaciones con estado (pendiente / completado) y puntaje previo
- Pantalla de instrucciones con duración y número de preguntas
- Toma de quiz con timer de cuenta regresiva (se vuelve rojo en ≤30 s)
- Navegación entre preguntas con dots de progreso
- Envío automático al agotar el tiempo
- Guard anti-doble envío
- Pantalla de resultados con animación de puntaje, detalle de respuestas y gradiente dinámico (verde ≥ 60 % / rojo < 60 %)

#### Módulo `:feature:forum`
- Lista de conversaciones filtradas por curso o soporte (pestañas)
- Badges de rol: docente / estudiante
- Detalle de conversación con burbujas de chat diferenciadas
- Envío de mensajes con recarga automática

#### Módulo `:feature:certificate`
- Verificación de elegibilidad basada en progreso del curso
- Generación de certificado PDF bajo demanda
- Descarga y apertura vía `Intent.ACTION_VIEW`

#### Design System (`:core:ui`)
- Paleta dark: Background `#0F1729`, Accent `#6C63FF`, Success `#4ECDC4`, Warm `#FF6B6B`, Amber `#FFB347`
- Tipografía: DM Sans (body) + Space Grotesk (headings y números)
- Shapes: 8 / 14 / 20 / 28 dp
- Spacing: 4 / 8 / 12 / 16 / 20 / 24 / 32 / 48 dp
- Componentes base: `DojoLearnCard`, `DojoLearnGradientButton`, `DojoLearnTextField`, `DojoLearnProgressBar`, `DojoLearnTag`, `DojoLearnErrorBanner`, `StaggeredItem`, `ConfettiOverlay`
- Animaciones: entrada escalonada (staggered 80 ms/item), escala en botones al presionar, barra de progreso animada

#### Navegación
- NavGraph type-safe con `@Serializable` routes
- Transiciones fade suaves (220 ms) sin flash blanco entre pantallas
- Window background oscuro (`#0F1729`) sincronizado con el tema de la app

#### Testing
- Unit tests con JUnit 5 + MockK + Turbine: `LoginViewModel`, `DashboardViewModel`, `QuizViewModel`, `LoginWithEmailUseCase`, `GetDashboardDataUseCase`
- UI tests con Compose Test Rule: `LoginScreen`, `OnboardingScreen`, `QuizListScreen`

### Técnico
- `CancellationException` re-lanzada en todos los repositorios para respetar la transparencia de excepciones en Flow
- `MockInterceptor` normaliza el path (`/api/v1/` → `/`) antes de buscar en el mapa de mocks
- Todas las pantallas respetan `WindowInsets` (status bar y navigation bar)
