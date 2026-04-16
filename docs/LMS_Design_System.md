# Design System & Flow Spec — LMS Android App

## 1. Flujo de navegación actualizado

```
SplashScreen (auto-check token)
  │
  ├── Token válido → MainGraph
  │
  └── Sin token → LoginScreen
        │
        ├── [Modo Mock] → "Ingresar (modo prueba)" → skip auth
        ├── [Producción] → Email + Password
        ├── Google Sign-In (Credential Manager)
        └── Facebook Login
              │
              ▼
        OnboardingScreen (4 slides, solo primera vez)
              │
              ▼
        MainGraph (BottomNav)
          ├── Dashboard
          ├── Mis Cursos
          ├── Mensajes
          └── Perfil
```

### Fake Login — Implementación

```kotlin
// En AuthRepository (debug flavor)
class FakeAuthRepository @Inject constructor(
    private val tokenManager: TokenManager,
    private val context: Context
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthToken> {
        delay(1200) // Simular latencia
        val json = context.assets.open("mock/auth_login.json")
            .bufferedReader().readText()
        val response = gson.fromJson(json, AuthLoginResponse::class.java)
        val token = AuthToken(
            accessToken = response.data.token,
            expiredAt = response.data.expiredAt
        )
        tokenManager.saveToken(token)
        return Result.success(token)
    }

    override suspend fun loginWithGoogle(idToken: String): Result<AuthToken> {
        return login("google@mock.com", "mock") // Mismo flujo fake
    }

    override suspend fun loginWithFacebook(accessToken: String): Result<AuthToken> {
        return login("facebook@mock.com", "mock")
    }
}
```

### LoginScreen — Especificación completa

La pantalla de login tiene 4 zonas verticales:

```
┌──────────────────────────────────┐
│         Logo + Branding          │
│     🎓 LearnApp                  │
│   "Tu plataforma de aprendizaje" │
├──────────────────────────────────┤
│    📧 Email input                │
│    🔒 Password input  [👁]       │
│         ¿Olvidaste tu contraseña?│
│    [ Iniciar sesión ]  (gradient)│
├──────────────────────────────────┤
│    ────── o continúa con ──────  │
│    [ G Google ]  [ f Facebook ]  │
├──────────────────────────────────┤
│    - - - - - - - - - - - - - -   │
│    🧪 Ingresar modo prueba      │
│    (solo visible en BuildConfig  │
│     .DEBUG)                      │
└──────────────────────────────────┘
```

#### Campos del formulario

| Campo | Tipo | Validación | Error |
|-------|------|-----------|-------|
| Email | TextFieldType.Email | Regex email válido | "Email no válido" |
| Contraseña | TextFieldType.Password | min 6 chars | "Mínimo 6 caracteres" |

#### Compose — LoginScreen

```kotlin
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit,
    onNavigateToForgotPassword: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Credential Manager (unifica Google + password guardados)
    val credentialManager = remember { CredentialManager.create(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LmsColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = LmsDimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))

        // ── Logo ──
        LmsLogo()
        Spacer(Modifier.height(32.dp))

        // ── Email input ──
        LmsTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChanged,
            label = "Correo electrónico",
            placeholder = "tu@email.com",
            keyboardType = KeyboardType.Email,
            leadingIcon = Icons.Rounded.Email,
            isError = uiState.emailError != null,
            errorMessage = uiState.emailError
        )
        Spacer(Modifier.height(12.dp))

        // ── Password input ──
        LmsTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChanged,
            label = "Contraseña",
            placeholder = "••••••••",
            isPassword = true,
            leadingIcon = Icons.Rounded.Lock,
            isError = uiState.passwordError != null,
            errorMessage = uiState.passwordError
        )

        // ── Forgot password ──
        TextButton(
            onClick = onNavigateToForgotPassword,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                "¿Olvidaste tu contraseña?",
                color = LmsColors.AccentLight,
                style = LmsTypography.bodySmall
            )
        }

        // ── Error general (ej: credenciales inválidas) ──
        AnimatedVisibility(visible = uiState.generalError != null) {
            LmsErrorBanner(message = uiState.generalError ?: "")
        }

        Spacer(Modifier.height(8.dp))

        // ── Botón login principal ──
        LmsGradientButton(
            text = if (uiState.isLoading) "Ingresando..." else "Iniciar sesión",
            gradient = LmsColors.AccentGradient,
            enabled = !uiState.isLoading,
            onClick = viewModel::loginWithEmail
        )

        Spacer(Modifier.height(20.dp))

        // ── Divider ──
        LmsDividerWithText("o continúa con")

        Spacer(Modifier.height(16.dp))

        // ── Social login buttons ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LmsSocialButton(
                text = "Google",
                icon = R.drawable.ic_google,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.loginWithGoogle(credentialManager) }
            )
            LmsSocialButton(
                text = "Facebook",
                icon = R.drawable.ic_facebook,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.loginWithFacebook() }
            )
        }

        // ── Mock bypass (solo debug) ──
        if (BuildConfig.DEBUG) {
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(
                color = LmsColors.BorderLight,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Spacer(Modifier.height(16.dp))
            LmsMockLoginButton(onClick = viewModel::loginMock)
            Text(
                "Usa datos mock para validar flujos sin backend",
                style = LmsTypography.labelSmall,
                color = LmsColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(32.dp))
    }

    // Login success side-effect
    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onLoginSuccess()
    }
}
```

#### LoginViewModel

```kotlin
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val loginWithGoogleUseCase: LoginWithGoogleUseCase,
    private val loginWithFacebookUseCase: LoginWithFacebookUseCase,
    private val loginMockUseCase: LoginMockUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun loginWithEmail() {
        val state = _uiState.value
        // Validaciones
        if (!state.email.isValidEmail()) {
            _uiState.update { it.copy(emailError = "Email no válido") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(passwordError = "Mínimo 6 caracteres") }
            return
        }
        executeLogin { loginUseCase(state.email, state.password) }
    }

    fun loginWithGoogle(credentialManager: CredentialManager) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // Credential Manager request → idToken
            // loginWithGoogleUseCase(idToken)
        }
    }

    fun loginWithFacebook() {
        // Facebook LoginManager → accessToken
        // loginWithFacebookUseCase(accessToken)
    }

    fun loginMock() {
        executeLogin { loginMockUseCase() }
    }

    private fun executeLogin(action: suspend () -> Result<AuthToken>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            action()
                .onSuccess { _uiState.update { it.copy(isLoading = false, isLoggedIn = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, generalError = e.message) }
                }
        }
    }
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
)
```

#### ForgotPasswordScreen

```kotlin
@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    // Campo de email + botón "Enviar enlace"
    // Success state: ícono ✉️ + "Hemos enviado un enlace a {email}"
    // Botón "Volver al login"
}
```

#### Componentes del login

```kotlin
// Input con label, placeholder, ícono, toggle password
@Composable
fun LmsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    leadingIcon: ImageVector? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
)

// Botón social (borde, ícono a la izquierda)
@Composable
fun LmsSocialButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
)

// Botón mock (borde dashed, fondo accentSoft)
@Composable
fun LmsMockLoginButton(onClick: () -> Unit)

// Banner de error con ícono ⚠
@Composable
fun LmsErrorBanner(message: String)

// Divider con texto centrado "o continúa con"
@Composable
fun LmsDividerWithText(text: String)
```

### Onboarding — DataStore Flag

```kotlin
// OnboardingPreferences.kt
class OnboardingPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

    val isCompleted: Flow<Boolean> = dataStore.data
        .map { it[ONBOARDING_COMPLETED] ?: false }

    suspend fun markCompleted() {
        dataStore.edit { it[ONBOARDING_COMPLETED] = true }
    }
}

// En el NavGraph, después de login exitoso:
val onboardingCompleted by onboardingPrefs.isCompleted.collectAsState(initial = null)
when (onboardingCompleted) {
    null -> { /* Loading */ }
    false -> navController.navigate("onboarding")
    true -> navController.navigate("main")
}
```

---

## 2. Design Tokens — Compose Theme

### Color palette

```kotlin
// ui/theme/Color.kt
object LmsColors {
    // Backgrounds
    val Background = Color(0xFF0F1729)
    val BackgroundCard = Color(0xFF1A2342)
    val BackgroundCardHover = Color(0xFF1E2A4A)
    val BackgroundSurface = Color(0xFF141D35)

    // Primary accent (Indigo/Purple)
    val Accent = Color(0xFF6C63FF)
    val AccentLight = Color(0xFF8B83FF)
    val AccentSoft = Color(0xFF6C63FF).copy(alpha = 0.12f)
    val AccentGlow = Color(0xFF6C63FF).copy(alpha = 0.30f)

    // Semantic colors
    val Warm = Color(0xFFFF6B6B)       // Errors, quizzes, urgency
    val WarmSoft = Color(0xFFFF6B6B).copy(alpha = 0.12f)
    val Success = Color(0xFF4ECDC4)     // Completed, forums, positive
    val SuccessSoft = Color(0xFF4ECDC4).copy(alpha = 0.12f)
    val Amber = Color(0xFFFFB347)       // Warnings, packages, highlights
    val AmberSoft = Color(0xFFFFB347).copy(alpha = 0.12f)

    // Text
    val TextPrimary = Color(0xFFF0F0F5)
    val TextSecondary = Color(0xFF8892B0)
    val TextMuted = Color(0xFF5A6380)

    // Borders
    val Border = Color.White.copy(alpha = 0.06f)
    val BorderLight = Color.White.copy(alpha = 0.10f)

    // Gradients (definidos como Brush)
    val AccentGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF6C63FF), Color(0xFF4158D0))
    )
    val SuccessGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF4ECDC4), Color(0xFF2C9F97))
    )
    val WarmGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF6B6B), Color(0xFFD44040))
    )
    val AmberGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFFB347), Color(0xFFD4872E))
    )
}
```

### Typography

```kotlin
// ui/theme/Type.kt
// Fuentes: DM Sans (body) + Space Grotesk (headings, números)
// Importar via Google Fonts dependency o .ttf en res/font/

val DmSans = FontFamily(
    Font(R.font.dm_sans_regular, FontWeight.Normal),
    Font(R.font.dm_sans_medium, FontWeight.Medium),
    Font(R.font.dm_sans_bold, FontWeight.Bold),
)

val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
)

val LmsTypography = Typography(
    // Headings — Space Grotesk
    headlineLarge = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        color = LmsColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = LmsColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = LmsColors.TextPrimary
    ),

    // Titles — DM Sans Bold
    titleLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),

    // Body — DM Sans Regular
    bodyLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = LmsColors.TextSecondary
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = LmsColors.TextSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = LmsColors.TextSecondary
    ),

    // Labels
    labelLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = LmsColors.TextMuted
    ),
)
```

### Shape system

```kotlin
// ui/theme/Shape.kt
val LmsShapes = Shapes(
    small = RoundedCornerShape(8.dp),       // Tags, badges, chips
    medium = RoundedCornerShape(14.dp),      // Buttons, inputs, tabs
    large = RoundedCornerShape(20.dp),       // Cards, dialogs
    extraLarge = RoundedCornerShape(28.dp),  // Onboarding icons, modals
)
```

### Spacing & Sizing

```kotlin
object LmsDimens {
    val SpacingXs = 4.dp
    val SpacingSm = 8.dp
    val SpacingMd = 12.dp
    val SpacingLg = 16.dp
    val SpacingXl = 20.dp
    val SpacingXxl = 24.dp
    val Spacing3xl = 32.dp
    val Spacing4xl = 48.dp

    val CardPadding = 20.dp
    val ScreenPadding = 20.dp

    val IconSizeSm = 24.dp
    val IconSizeMd = 32.dp
    val IconSizeLg = 48.dp
    val IconSizeXl = 56.dp

    val AvatarSizeSm = 32.dp
    val AvatarSizeMd = 44.dp
    val AvatarSizeLg = 64.dp

    val ProgressBarHeight = 6.dp
    val BottomNavHeight = 64.dp
}
```

---

## 3. Componentes base reutilizables

### LmsCard

```kotlin
@Composable
fun LmsCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,  // top accent line
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) { onClick() }
                else Modifier
            ),
        shape = LmsShapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isHovered) LmsColors.BackgroundCardHover
                            else LmsColors.BackgroundCard
        ),
        border = BorderStroke(1.dp, LmsColors.Border),
    ) {
        Box {
            if (accentColor != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(accentColor, Color.Transparent)
                            )
                        )
                )
            }
            Column(
                modifier = Modifier.padding(LmsDimens.CardPadding),
                content = content
            )
        }
    }
}
```

### LmsProgressBar

```kotlin
@Composable
fun LmsProgressBar(
    percent: Float,  // 0f..100f
    color: Color = LmsColors.Accent,
    modifier: Modifier = Modifier
) {
    val animatedPercent by animateFloatAsState(
        targetValue = percent,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(LmsDimens.ProgressBarHeight)
            .clip(RoundedCornerShape(3.dp))
            .background(LmsColors.BackgroundSurface)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedPercent / 100f)
                .background(
                    Brush.horizontalGradient(
                        listOf(color, color.copy(alpha = 0.67f))
                    )
                )
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
```

### LmsGradientButton

```kotlin
@Composable
fun LmsGradientButton(
    text: String,
    gradient: Brush = LmsColors.AccentGradient,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(LmsShapes.medium)
            .background(gradient)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = LmsTypography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
```

### Tag / Chip

```kotlin
@Composable
fun LmsTag(
    text: String,
    backgroundColor: Color = LmsColors.AccentSoft,
    textColor: Color = LmsColors.AccentLight,
) {
    Text(
        text = text,
        style = LmsTypography.labelSmall.copy(
            color = textColor,
            fontWeight = FontWeight.Medium,
        ),
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}
```

---

## 4. Onboarding — Especificación de pantallas

### Datos de cada slide

```kotlin
data class OnboardingPage(
    val iconEmoji: String,       // O usar un @DrawableRes
    val title: String,
    val subtitle: String,
    val gradient: Brush,
    val backgroundDecorations: List<FloatingDecoration>
)

val onboardingPages = listOf(
    OnboardingPage(
        iconEmoji = "🎓",
        title = "Tu espacio de aprendizaje",
        subtitle = "Accede a tus cursos, materiales y evaluaciones desde un solo lugar. Aprende a tu ritmo.",
        gradient = LmsColors.AccentGradient,
        backgroundDecorations = listOf(/*...*/)
    ),
    OnboardingPage(
        iconEmoji = "📹",
        title = "Videos y contenido interactivo",
        subtitle = "Clases en video, material HTML enriquecido y archivos descargables. Todo el contenido que necesitas.",
        gradient = LmsColors.SuccessGradient,
        backgroundDecorations = listOf(/*...*/)
    ),
    OnboardingPage(
        iconEmoji = "📝",
        title = "Evalúa tu progreso",
        subtitle = "Toma quizzes cronometrados, participa en foros de discusión y obtén certificados al completar tus cursos.",
        gradient = LmsColors.WarmGradient,
        backgroundDecorations = listOf(/*...*/)
    ),
    OnboardingPage(
        iconEmoji = "📊",
        title = "Avanza paso a paso",
        subtitle = "Visualiza tu progreso en tiempo real, marca temas completados y alcanza tus metas de aprendizaje.",
        gradient = LmsColors.AmberGradient,
        backgroundDecorations = listOf(/*...*/)
    ),
)
```

### Compose: HorizontalPager

```kotlin
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    onSkip: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(LmsColors.Background)) {
        // Skip button (top-right)
        TextButton(
            onClick = onSkip,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Text("Omitir", color = LmsColors.TextSecondary)
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardingPageContent(onboardingPages[page])
            }

            // Dot indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                repeat(onboardingPages.size) { i ->
                    val isActive = pagerState.currentPage == i
                    Box(
                        Modifier
                            .animateContentSize()
                            .height(8.dp)
                            .width(if (isActive) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) LmsColors.Accent
                                else LmsColors.TextMuted
                            )
                    )
                }
            }

            // Action button
            LmsGradientButton(
                text = if (pagerState.currentPage == onboardingPages.lastIndex)
                    "Comenzar" else "Siguiente",
                gradient = onboardingPages[pagerState.currentPage].gradient,
                onClick = {
                    if (pagerState.currentPage == onboardingPages.lastIndex) {
                        onFinish()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)
            )
        }
    }
}
```

---

## 5. Dashboard — Secciones

| Sección | Componente | Datos |
|---------|-----------|-------|
| Header | Greeting + Avatar | Profile name, avatar URL |
| Stats Row | 4× StatCard horizontal | Conteo de subscriptions por estado |
| Quick Actions | 5× circular icons | Navegación rápida a secciones |
| Progress Overview | Ring chart + texto | Promedio de `courses-advances` |
| Tab selector | Segmented control 3 tabs | En progreso / Completados / Paquetes |
| Course List | LazyColumn de CourseCards | Subscriptions + course advances |
| Package Card | Expandible con lista | Learning package + items |

### Color mapping por curso

```kotlin
fun courseAccentColor(index: Int): Color {
    val colors = listOf(
        LmsColors.Accent,
        LmsColors.Success,
        LmsColors.Warm,
        LmsColors.Amber
    )
    return colors[index % colors.size]
}
```

---

## 6. Animaciones clave

| Elemento | Tipo | Spec |
|----------|------|------|
| Splash logo | Scale + fade | 0.8s, cubic-bezier(0.4,0,0.2,1) |
| Onboarding slide | Translate X + fade | 0.4s, con direction |
| Card appear | Translate Y + fade | 0.5s staggered (delay = index * 120ms) |
| Progress bar fill | Width animation | 1.2s, FastOutSlowInEasing |
| Progress ring | Stroke dashoffset | 1s, cubic-bezier |
| Tab switch | Crossfade | 0.3s |
| Button hover/press | Scale | translateY(-2dp) on press |

### Staggered entry pattern

```kotlin
@Composable
fun StaggeredItem(
    index: Int,
    delayPerItem: Int = 120,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(index.toLong() * delayPerItem)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically(
            initialOffsetY = { 60 },
            animationSpec = tween(500, easing = FastOutSlowInEasing)
        )
    ) {
        content()
    }
}

// Uso en LazyColumn:
items(courses.size) { index ->
    StaggeredItem(index = index) {
        CourseCard(course = courses[index])
    }
}
```

---

## 7. Glow / Background effects en Compose

```kotlin
// Orb decorativo con blur
@Composable
fun GlowOrb(
    color: Color,
    size: Dp,
    offsetX: Dp,
    offsetY: Dp,
    alpha: Float = 0.08f
) {
    Box(
        modifier = Modifier
            .offset(offsetX, offsetY)
            .size(size)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = alpha),
                        Color.Transparent
                    )
                ),
                shape = CircleShape
            )
            .blur(40.dp)
    )
}

// En cualquier screen:
Box(modifier = Modifier.fillMaxSize()) {
    GlowOrb(
        color = LmsColors.Accent,
        size = 300.dp,
        offsetX = (-60).dp,
        offsetY = (-80).dp
    )
    // ... content
}
```

---

## 8. Bottom Navigation

```kotlin
enum class LmsTab(
    val label: String,
    val icon: ImageVector,  // O usar custom icons
    val route: String
) {
    HOME("Inicio", Icons.Rounded.Home, "dashboard"),
    COURSES("Cursos", Icons.Rounded.MenuBook, "courses"),
    MESSAGES("Mensajes", Icons.Rounded.Chat, "messages"),
    PROFILE("Perfil", Icons.Rounded.Person, "profile"),
}
```

Estilo: fondo con blur (`BackgroundSurface` al 94% opacity), border top sutil, indicador de punto activo debajo del icono seleccionado en `Accent` color. Sin labels cuando no está seleccionado (mostrar solo iconos, label aparece en el activo).