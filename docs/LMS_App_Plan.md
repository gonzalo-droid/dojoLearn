# Plan de desarrollo — LMS Android App

## 1. Tech stack propuesto

| Capa | Tecnología |
|------|------------|
| Lenguaje | Kotlin 2.x |
| UI | Jetpack Compose + Material 3 |
| Navegación | Compose Navigation (type-safe routes) |
| Arquitectura | Clean Architecture (3 capas) + MVVM |
| DI | Hilt |
| Red | Retrofit 2 + OkHttp (interceptor JWT) + Kotlin Serialization |
| Local | Room (cache), DataStore (sesión/prefs) |
| Async | Coroutines + Flow |
| Imágenes | Coil |
| Video | Vimeo Player SDK / WebView embebido |
| HTML render | WebView (contenido de temas) |
| Archivos | DownloadManager + FileProvider |
| PDF | Android PDF renderer / librería iText para certificados |
| Testing | JUnit 5, MockK, Turbine (Flows), Compose Testing |

---

## 2. Estructura de módulos

```
:app                     → Application, MainActivity, NavGraph, Hilt setup
:core:network            → Retrofit client, interceptors, ApiResult wrapper
:core:database           → Room DB, DAOs, entities de cache
:core:datastore          → DataStore para tokens y preferences
:core:ui                 → Theme, componentes compartidos, extensions
:core:common             → Utility classes, constants, date formatters
:feature:auth            → Login, registro, recuperación, sesión
:feature:dashboard       → Home con cursos en progreso/completados/paquetes
:feature:course          → Detalle, temario, reproducción, navegación temas
:feature:profile         → Datos personales, avatar, edición
:feature:quiz            → Evaluaciones, toma de quiz, resultados (Pro)
:feature:forum           → Foros, hilos, respuestas (Pro)
:feature:certificate     → Elegibilidad, generación, descarga PDF (Pro)
```

---

## 3. Entidades de dominio principales

```kotlin
// === Auth ===
data class User(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phone: String?,
    val documentId: String?,
    val country: String?,
    val birthDate: LocalDate?,
    val gender: Gender?,
    val avatarUrl: String?
)

data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long
)

// === Courses ===
data class Course(
    val id: String,
    val title: String,
    val description: String,
    val coverImageUrl: String?,
    val instructors: List<Instructor>,
    val schedule: Schedule?,
    val progressPercent: Float,     // 0.0 - 1.0
    val status: CourseStatus        // IN_PROGRESS, COMPLETED, NOT_STARTED
)

data class Topic(
    val id: String,
    val courseId: String,
    val title: String,
    val order: Int,
    val contentType: TopicContentType,  // VIDEO, HTML, DOCUMENT
    val vimeoVideoId: String?,
    val htmlContent: String?,
    val attachments: List<Attachment>,
    val isCompleted: Boolean,
    val minSessionSeconds: Int?         // tiempo mínimo para auto-completar
)

data class Attachment(
    val id: String,
    val name: String,
    val url: String,
    val mimeType: String,
    val sizeBytes: Long
)

// === Quiz (Pro) ===
data class Quiz(
    val id: String,
    val courseId: String,
    val title: String,
    val instructions: String,
    val timeLimitSeconds: Int,
    val totalQuestions: Int,
    val status: QuizStatus,         // PENDING, IN_PROGRESS, COMPLETED
    val previousScore: Float?
)

data class Question(
    val id: String,
    val text: String,
    val options: List<Option>,
    val order: Int
)

data class QuizResult(
    val quizId: String,
    val score: Float,
    val answers: List<AnswerResult>  // incluye elegida vs correcta
)

// === Forum (Pro) ===
data class ForumThread(
    val id: String,
    val courseId: String,
    val title: String,
    val author: User,
    val createdAt: Instant,
    val replyCount: Int
)

data class ForumMessage(
    val id: String,
    val threadId: String,
    val parentId: String?,          // null = root, non-null = reply
    val author: User,
    val content: String,
    val createdAt: Instant
)

// === Certificate (Pro) ===
data class Certificate(
    val id: String,
    val courseId: String,
    val courseTitle: String,
    val issuedAt: Instant,
    val downloadUrl: String?,
    val isEligible: Boolean
)
```

---

## 4. Pantallas y navegación

### NavGraph principal

```
SplashScreen
  ├── (no token) → AuthGraph
  │     ├── LoginScreen
  │     ├── ForgotPasswordScreen
  │     └── (login success) → MainGraph
  └── (token válido) → MainGraph

MainGraph (BottomNav)
  ├── Tab: Dashboard
  │     └── DashboardScreen (cursos progreso/completados/paquetes)
  ├── Tab: Mis Cursos
  │     ├── CourseListScreen
  │     └── CourseDetailScreen(courseId)
  │           ├── TopicScreen(topicId)    → video / HTML / adjuntos
  │           ├── QuizListScreen(courseId)          [Pro]
  │           │     ├── QuizInstructionsScreen(quizId)
  │           │     ├── QuizTakingScreen(quizId)
  │           │     └── QuizResultScreen(quizId)
  │           ├── ForumListScreen(courseId)         [Pro]
  │           │     └── ForumThreadScreen(threadId)
  │           └── CertificateScreen(courseId)       [Pro]
  └── Tab: Perfil
        └── ProfileScreen
              └── EditProfileScreen
```

---

## 5. Plan de sprints (estimación)

### Sprint 1 — Fundación (1 semana)
- Setup del proyecto multi-módulo
- Configuración de Hilt, Retrofit, Room, DataStore
- Theme Material 3 y componentes base
- Interceptor JWT con refresh automático
- Wrapper `ApiResult<T>` (Success / Error / Loading)

### Sprint 2 — Auth + Onboarding (1.5 semanas)
- LoginScreen con formulario email/contraseña (validaciones inline)
- Login con Google Sign-In (Credential Manager API)
- Login con Facebook (Facebook SDK / LoginManager)
- Botón "Ingresar modo prueba" (solo en debug, usa FakeAuthRepository)
- Almacenamiento seguro de tokens (EncryptedSharedPreferences o DataStore)
- Splash con verificación de sesión existente
- Logout (limpiar tokens + navegar a login)
- Pantalla de recuperación de contraseña vía email
- OnboardingScreen: 4 slides con HorizontalPager (solo primera vez, flag en DataStore)
- Componentes: LmsTextField, LmsSocialButton, LmsGradientButton, LmsErrorBanner

### Sprint 3 — Dashboard + listado de cursos (1 semana)
- Endpoint de cursos del usuario
- DashboardScreen: secciones en progreso / completados / paquetes
- Barra de progreso por curso
- Pull-to-refresh
- Caché local con Room

### Sprint 4 — Detalle de curso + temario (1 semana)
- CourseDetailScreen: info, docentes, cronograma, documentos
- Lista de temas con estado (completado / pendiente)
- Navegación anterior/siguiente entre temas
- Marcado manual de tema como completado
- Indicador de progreso del curso

### Sprint 5 — Contenido de temas (1.5 semanas)
- Reproducción de video Vimeo (WebView embebido o SDK)
- Renderizado de HTML en WebView
- Descarga de archivos adjuntos (DownloadManager + notificación)
- Apertura de archivos con intent implícito
- Progreso automático por tiempo mínimo de sesión (CountDownTimer / coroutine delay)

### Sprint 6 — Perfil de usuario (0.5 semanas)
- Pantalla de visualización de datos personales
- Pantalla de edición (nombre, apellidos, email, teléfono, documento, país, fecha nacimiento, género)
- Subida de avatar (cámara / galería → multipart upload)
- Validaciones de formulario

### Sprint 7 — Evaluaciones / Quiz [Pro] (1.5 semanas)
- Listado de evaluaciones del curso con estado y puntaje previo
- Pantalla de instrucciones pre-quiz
- Motor de quiz: preguntas MCQ, selección, navegación
- Temporizador regresivo con CountDownTimer
- Auto-submit al expirar el tiempo
- Pantalla de resultados: respuesta elegida vs correcta, puntaje

### Sprint 8 — Foros [Pro] (1 semana)
- Listado de foros del curso
- Pantalla de hilo: mensajes anidados (tree structure)
- UI de mensajes anidados (indent por nivel de profundidad)
- Responder a un mensaje
- Paginación / lazy loading de mensajes

### Sprint 9 — Certificados [Pro] (0.5 semanas)
- Validación de elegibilidad (endpoint)
- Generación y descarga de PDF
- Listado de certificados obtenidos
- Compartir certificado

### Sprint 10 — Polish + QA (1 semana)
- Manejo global de errores y estados vacíos
- Offline handling básico (caché + indicadores)
- Loading states y shimmer effects
- Deep linking (si aplica)
- Testing: unit tests de UseCases y ViewModels
- UI testing de flujos críticos (login, quiz)

**Total estimado: ~10 semanas**

---

## 6. Patrones clave de implementación

### JWT Interceptor con refresh automático

```kotlin
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Chain): Response {
        val token = tokenManager.getAccessToken()
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()

        val response = chain.proceed(request)

        if (response.code == 401) {
            synchronized(this) {
                val newToken = tokenManager.refreshToken()
                    ?: throw UnauthorizedException()
                val retryRequest = request.newBuilder()
                    .header("Authorization", "Bearer $newToken")
                    .build()
                response.close()
                return chain.proceed(retryRequest)
            }
        }
        return response
    }
}
```

### Wrapper de resultado para la capa Data → Domain

```kotlin
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val code: Int, val message: String) : ApiResult<Nothing>
    data object Loading : ApiResult<Nothing>
}

// Extension para mapear en el ViewModel
fun <T> Flow<ApiResult<T>>.asUiState(): Flow<UiState<T>> = map { result ->
    when (result) {
        is ApiResult.Loading -> UiState.Loading
        is ApiResult.Success -> UiState.Success(result.data)
        is ApiResult.Error -> UiState.Error(result.message)
    }
}
```

### Progreso automático por tiempo en tema

```kotlin
class TopicViewModel @Inject constructor(
    private val markTopicComplete: MarkTopicCompleteUseCase
) : ViewModel() {

    private var sessionStartTime: Long = 0L

    fun onTopicVisible(topic: Topic) {
        sessionStartTime = System.currentTimeMillis()
    }

    fun onTopicHidden(topic: Topic) {
        val elapsed = (System.currentTimeMillis() - sessionStartTime) / 1000
        val minRequired = topic.minSessionSeconds ?: return

        if (elapsed >= minRequired && !topic.isCompleted) {
            viewModelScope.launch {
                markTopicComplete(topic.id)
            }
        }
    }
}
```

### Temporizador de quiz

```kotlin
class QuizTimerManager {
    private var timerJob: Job? = null
    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds

    fun start(durationSeconds: Int, scope: CoroutineScope, onExpired: () -> Unit) {
        _remainingSeconds.value = durationSeconds.toLong()
        timerJob = scope.launch {
            while (_remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.update { it - 1 }
            }
            onExpired()
        }
    }

    fun cancel() { timerJob?.cancel() }
}
```

---

## 7. Endpoints API esperados (contrato)

```
POST   /auth/login                 → { email, password } → { token, expired_at }
POST   /auth/login-google         → { id_token } → { token, expired_at }
POST   /auth/login-facebook       → { access_token } → { token, expired_at }
POST   /auth/refresh               → { refreshToken } → { token, expired_at }
POST   /auth/forgot-password       → { email } → void
POST   /auth/logout                → void

GET    /users/me                   → User
PUT    /users/me                   → { ...fields } → User
POST   /users/me/avatar            → multipart file → { avatarUrl }

GET    /dashboard                  → { inProgress[], completed[], packages[] }

GET    /courses                    → Course[]
GET    /courses/:id                → CourseDetail (temario, docentes, schedule, docs)
GET    /courses/:id/topics         → Topic[]
GET    /topics/:id                 → TopicDetail (htmlContent, vimeoId, attachments)
POST   /topics/:id/complete        → void
POST   /topics/:id/session         → { seconds } → void (registrar tiempo)

GET    /courses/:id/quizzes        → Quiz[]             [Pro]
GET    /quizzes/:id                → QuizDetail + Question[]  [Pro]
POST   /quizzes/:id/submit         → { answers[] } → QuizResult  [Pro]

GET    /courses/:id/forums         → ForumThread[]       [Pro]
GET    /forums/:id/messages        → ForumMessage[]      [Pro]
POST   /forums/:id/messages        → { content, parentId? } → ForumMessage [Pro]

GET    /courses/:id/certificate    → Certificate         [Pro]
POST   /courses/:id/certificate    → void (generar)      [Pro]
GET    /certificates               → Certificate[]       [Pro]
```

---

## 8. Consideraciones técnicas

**Seguridad**: Tokens JWT almacenados en EncryptedSharedPreferences. Certificate pinning en OkHttp para producción. ProGuard/R8 con reglas para Retrofit y Kotlin Serialization.

**Video Vimeo**: Evaluar Vimeo Player SDK vs WebView con iframe embed. El SDK da más control (eventos de reproducción para tracking), pero el WebView es más ligero y no requiere dependencia extra. Decisión depende de si se necesita tracking de tiempo de video.

**Offline**: Room como caché de cursos y temas. NetworkBoundResource pattern para fetch + cache. Los quizzes solo online (integridad). Foros online-first con retry.

**Mensajes anidados (foros)**: Modelar como flat list con `parentId` y construir el árbol en el UseCase. Renderizar con indent por nivel (max 3-4 niveles). Usar `LazyColumn` con items agrupados.

**Certificados PDF**: Si el backend genera el PDF, solo descargar. Si es client-side, usar `iText` o `Android PdfDocument` API. Recomendación: backend genera, cliente descarga.

**Feature flags**: Separar features Pro con un flag desde el backend (`user.plan = "pro"`) para mostrar/ocultar secciones condicionalmente en la UI sin builds separados.