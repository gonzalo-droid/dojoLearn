package com.gondroid.dojolearn.feature.auth.presentation.onboarding

import androidx.compose.ui.graphics.Brush
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors

data class OnboardingPage(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val gradient: Brush,
)

val onboardingPages = listOf(
    OnboardingPage(
        emoji = "\uD83C\uDF93",
        title = "Tu espacio de aprendizaje",
        subtitle = "Accede a cursos de alta calidad diseñados para impulsar tu carrera profesional",
        gradient = DojoLearnColors.AccentGradient,
    ),
    OnboardingPage(
        emoji = "\uD83D\uDCF9",
        title = "Videos y contenido interactivo",
        subtitle = "Aprende con videos HD, ejercicios prácticos y material descargable",
        gradient = DojoLearnColors.SuccessGradient,
    ),
    OnboardingPage(
        emoji = "\uD83D\uDCDD",
        title = "Evalúa tu progreso",
        subtitle = "Realiza quizzes y evaluaciones para reforzar lo aprendido en cada módulo",
        gradient = DojoLearnColors.WarmGradient,
    ),
    OnboardingPage(
        emoji = "\uD83D\uDCCA",
        title = "Avanza paso a paso",
        subtitle = "Sigue tu progreso con métricas claras y celebra cada logro alcanzado",
        gradient = DojoLearnColors.AmberGradient,
    ),
)
