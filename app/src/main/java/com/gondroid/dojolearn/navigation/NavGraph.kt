package com.gondroid.dojolearn.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gondroid.dojolearn.feature.auth.presentation.forgotpassword.ForgotPasswordRoute as ForgotPasswordComposable
import com.gondroid.dojolearn.feature.auth.presentation.login.LoginScreen
import com.gondroid.dojolearn.feature.auth.presentation.onboarding.OnboardingRoute as OnboardingComposable
import com.gondroid.dojolearn.feature.auth.presentation.splash.SplashRoute as SplashComposable
import com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.DashboardRoute as DashboardScreen
import com.gondroid.dojolearn.feature.course.presentation.coursedetail.CourseDetailRoute as CourseDetailScreen
import com.gondroid.dojolearn.feature.course.presentation.topic.TopicRoute as TopicScreen
import com.gondroid.dojolearn.feature.profile.presentation.profile.ProfileRoute as ProfileScreen
import com.gondroid.dojolearn.feature.profile.presentation.edit.EditProfileRoute as EditProfileScreen
import com.gondroid.dojolearn.feature.profile.presentation.payments.PaymentsListRoute as PaymentsListScreen
import com.gondroid.dojolearn.feature.quiz.presentation.quiz.QuizListRoute as QuizListScreen
import com.gondroid.dojolearn.feature.quiz.presentation.quiz.QuizRoute as QuizScreen
import com.gondroid.dojolearn.feature.forum.presentation.forum.ConversationListRoute as ConversationListScreen
import com.gondroid.dojolearn.feature.forum.presentation.forum.ConversationDetailRoute as ConversationDetailScreen
import com.gondroid.dojolearn.feature.certificate.presentation.certificate.CertificateRoute as CertificateScreen
import kotlinx.serialization.Serializable

@Serializable data object SplashRoute
@Serializable data object LoginRoute
@Serializable data object ForgotPasswordRoute
@Serializable data object OnboardingRoute
@Serializable data object DashboardRoute
@Serializable data class CourseDetailRoute(val subscriptionId: Int, val courseId: Int)
@Serializable data class TopicRoute(val topicId: Int, val courseId: Int)
@Serializable data object ProfileRoute
@Serializable data object EditProfileRoute
@Serializable data object PaymentsRoute
@Serializable data class QuizListRoute(val courseId: Int)
@Serializable data class QuizRoute(val quizId: Int, val quizTitle: String)
@Serializable data class ConversationListRoute(val courseId: Int)
@Serializable data class ConversationDetailRoute(val conversationUuid: String, val conversationSubject: String?)
@Serializable data class CertificateRoute(val subscriptionId: Int, val courseName: String)

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        enterTransition = { fadeIn(animationSpec = tween(220)) },
        exitTransition = { fadeOut(animationSpec = tween(220)) },
        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
        popExitTransition = { fadeOut(animationSpec = tween(220)) },
    ) {
        composable<SplashRoute> {
            SplashComposable(
                onNavigateToLogin = {
                    navController.navigate(LoginRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(DashboardRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
            )
        }

        composable<LoginRoute> {
            LoginScreen(
                onNavigateToForgotPassword = {
                    navController.navigate(ForgotPasswordRoute)
                },
                onLoginSuccess = {
                    navController.navigate(DashboardRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                },
            )
        }

        composable<ForgotPasswordRoute> {
            ForgotPasswordComposable(
                onBack = { navController.popBackStack() },
            )
        }

        composable<OnboardingRoute> {
            OnboardingComposable(
                onFinish = {
                    navController.navigate(LoginRoute) {
                        popUpTo(OnboardingRoute) { inclusive = true }
                    }
                },
            )
        }

        composable<DashboardRoute> {
            DashboardScreen(
                onNavigateToProfile = { navController.navigate(ProfileRoute) },
                onNavigateToCourse = { subscriptionId, courseId ->
                    navController.navigate(CourseDetailRoute(subscriptionId, courseId))
                },
                onNavigateToQuizzes = { courseId ->
                    navController.navigate(QuizListRoute(courseId))
                },
                onNavigateToForum = { courseId ->
                    navController.navigate(ConversationListRoute(courseId))
                },
                onNavigateToCertificate = { subscriptionId, courseName ->
                    navController.navigate(CertificateRoute(subscriptionId, courseName))
                },
            )
        }

        composable<CourseDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<CourseDetailRoute>()
            CourseDetailScreen(
                onBack = { navController.popBackStack() },
                onNavigateToTopic = { topicId, courseId ->
                    navController.navigate(TopicRoute(topicId, courseId))
                },
            )
        }

        composable<TopicRoute> {
            TopicScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable<ProfileRoute> {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onNavigateToEdit = { navController.navigate(EditProfileRoute) },
                onNavigateToPayments = { navController.navigate(PaymentsRoute) },
            )
        }

        composable<EditProfileRoute> {
            EditProfileScreen(onBack = { navController.popBackStack() })
        }

        composable<PaymentsRoute> {
            PaymentsListScreen(onBack = { navController.popBackStack() })
        }

        composable<QuizListRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<QuizListRoute>()
            QuizListScreen(
                courseId = route.courseId,
                onBack = { navController.popBackStack() },
                onQuizSelected = { quizId, quizTitle ->
                    navController.navigate(QuizRoute(quizId, quizTitle))
                },
            )
        }

        composable<QuizRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<QuizRoute>()
            QuizScreen(
                quizId = route.quizId,
                quizTitle = route.quizTitle,
                onBack = { navController.popBackStack() },
            )
        }

        composable<ConversationListRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ConversationListRoute>()
            ConversationListScreen(
                courseId = route.courseId,
                onBack = { navController.popBackStack() },
                onConversationSelected = { conversation ->
                    navController.navigate(
                        ConversationDetailRoute(
                            conversationUuid = conversation.uuid,
                            conversationSubject = conversation.firstMessage.subject,
                        )
                    )
                },
            )
        }

        composable<ConversationDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ConversationDetailRoute>()
            ConversationDetailScreen(
                conversationUuid = route.conversationUuid,
                conversationSubject = route.conversationSubject,
                onBack = { navController.popBackStack() },
            )
        }

        composable<CertificateRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<CertificateRoute>()
            CertificateScreen(
                subscriptionId = route.subscriptionId,
                courseName = route.courseName,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
