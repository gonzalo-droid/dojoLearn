package com.gondroid.dojolearn.feature.dashboard.presentation.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.StaggeredItem
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.dashboard.domain.model.DashboardStats
import com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components.CourseCard
import com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components.PackageCard
import com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components.ProgressRing
import com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components.StatCard
import com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components.StatCardData
import kotlinx.coroutines.delay

private val cardAccentColors = listOf(
    DojoLearnColors.Accent,
    DojoLearnColors.Success,
    DojoLearnColors.Warm,
    DojoLearnColors.Amber,
)

@Composable
fun DashboardRoute(
    onNavigateToProfile: () -> Unit,
    onNavigateToCourse: (subscriptionId: Int, courseId: Int) -> Unit,
    onNavigateToQuizzes: (courseId: Int) -> Unit,
    onNavigateToForum: (courseId: Int) -> Unit,
    onNavigateToCertificate: (subscriptionId: Int, courseName: String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val firstInProgress = uiState.inProgressCourses.firstOrNull()
    val firstCompleted = uiState.completedCourses.firstOrNull()
    DashboardScreen(
        uiState = uiState,
        onTabSelected = viewModel::selectTab,
        onNavigateToProfile = onNavigateToProfile,
        onCourseClick = { subscriptionId -> onNavigateToCourse(subscriptionId, uiState.inProgressCourses.first { it.subscription.id == subscriptionId }.subscription.courseId) },
        onPackageClick = {},
        onRetry = viewModel::loadDashboard,
        onContinueCourse = { firstInProgress?.let { onNavigateToCourse(it.subscription.id, it.subscription.courseId) } },
        onNavigateToQuizzes = { firstInProgress?.let { onNavigateToQuizzes(it.subscription.courseId) } },
        onNavigateToForum = { firstInProgress?.let { onNavigateToForum(it.subscription.courseId) } },
        onNavigateToCertificate = { firstCompleted?.let { onNavigateToCertificate(it.subscription.id, it.subscription.course?.title ?: "") } },
    )
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onTabSelected: (DashboardTab) -> Unit,
    onNavigateToProfile: () -> Unit,
    onCourseClick: (Int) -> Unit,
    onPackageClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onContinueCourse: () -> Unit = {},
    onNavigateToQuizzes: () -> Unit = {},
    onNavigateToForum: () -> Unit = {},
    onNavigateToCertificate: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val currentCourses = when (uiState.activeTab) {
        DashboardTab.InProgress -> uiState.inProgressCourses
        DashboardTab.Completed -> uiState.completedCourses
        DashboardTab.Packages -> emptyList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DojoLearnColors.Background),
    ) {
        DashboardHeader(
            userName = uiState.userName,
            avatarUrl = uiState.userAvatar,
            onAvatarClick = onNavigateToProfile,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = DojoLearnDimens.Spacing4xl),
        ) {

        if (uiState.error != null) {
            item {
                Column(Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding)) {
                    DojoLearnErrorBanner(
                        message = uiState.error,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(DojoLearnDimens.SpacingSm))
                    TextButton(onClick = onRetry) {
                        Text("Reintentar", color = DojoLearnColors.Accent)
                    }
                }
            }
        }

        item {
            StatsRow(stats = uiState.stats)
        }

        item {
            QuickActionsRow(
                onNavigateToProfile = onNavigateToProfile,
                onContinueCourse = onContinueCourse,
                onNavigateToQuizzes = onNavigateToQuizzes,
                onNavigateToForum = onNavigateToForum,
                onNavigateToCertificate = onNavigateToCertificate,
            )
        }

        item {
            ProgressOverview(
                overallProgress = uiState.overallProgress,
                stats = uiState.stats,
            )
        }

        item {
            TabSelector(
                activeTab = uiState.activeTab,
                onTabSelected = onTabSelected,
            )
        }

        if (uiState.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DojoLearnDimens.Spacing3xl),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = DojoLearnColors.Accent)
                }
            }
        }

        if (uiState.activeTab == DashboardTab.Packages) {
            itemsIndexed(uiState.packages) { index, subscription ->
                subscription.learningPackage?.let { pkg ->
                    StaggeredItem(index = index) {
                        PackageCard(
                            learningPackage = pkg,
                            onClick = { onPackageClick(subscription.id) },
                            modifier = Modifier.padding(
                                horizontal = DojoLearnDimens.ScreenPadding,
                                vertical = DojoLearnDimens.SpacingSm,
                            ),
                        )
                    }
                }
            }
        } else {
            itemsIndexed(currentCourses) { index, courseWithProgress ->
                courseWithProgress.subscription.course?.let { course ->
                    StaggeredItem(index = index) {
                        CourseCard(
                            course = course,
                            progress = courseWithProgress.progress,
                            accentColor = cardAccentColors[index % cardAccentColors.size],
                            onClick = { onCourseClick(courseWithProgress.subscription.id) },
                            modifier = Modifier.padding(
                                horizontal = DojoLearnDimens.ScreenPadding,
                                vertical = DojoLearnDimens.SpacingSm,
                            ),
                        )
                    }
                }
            }
        }
        } // end LazyColumn
    } // end Column
}

@Composable
private fun DashboardHeader(
    userName: String,
    avatarUrl: String?,
    onAvatarClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = DojoLearnDimens.ScreenPadding,
                vertical = DojoLearnDimens.SpacingLg,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "Hola de nuevo \uD83D\uDC4B",
                style = DojoLearnTypography.bodyMedium,
                color = DojoLearnColors.TextSecondary,
            )
            Text(
                text = userName.ifBlank { "Estudiante" },
                style = DojoLearnTypography.headlineSmall,
                color = DojoLearnColors.TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
        AsyncImage(
            model = avatarUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(DojoLearnDimens.AvatarSizeMd)
                .clip(CircleShape)
                .background(DojoLearnColors.AccentSoft)
                .clickable(onClick = onAvatarClick),
        )
    }
}

@Composable
private fun StatsRow(stats: DashboardStats) {
    val cards = listOf(
        StatCardData(
            emoji = "\uD83D\uDCDA",
            value = stats.inProgressCount.toString(),
            label = "En curso",
            gradient = DojoLearnColors.AccentGradient,
        ),
        StatCardData(
            emoji = "\u2705",
            value = stats.completedCount.toString(),
            label = "Completados",
            gradient = DojoLearnColors.SuccessGradient,
        ),
        StatCardData(
            emoji = "\uD83D\uDCE6",
            value = stats.packagesCount.toString(),
            label = "Paquetes",
            gradient = DojoLearnColors.AmberGradient,
        ),
        StatCardData(
            emoji = "\uD83C\uDFC5",
            value = stats.certificatesCount.toString(),
            label = "Certificados",
            gradient = DojoLearnColors.WarmGradient,
        ),
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = DojoLearnDimens.ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
        modifier = Modifier.padding(bottom = DojoLearnDimens.SpacingLg),
    ) {
        itemsIndexed(cards) { index, card ->
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(index * 120L)
                visible = true
            }
            val alpha by animateFloatAsState(
                targetValue = if (visible) 1f else 0f,
                animationSpec = tween(300),
                label = "stat_alpha_$index",
            )
            StatCard(
                data = card,
                modifier = Modifier
                    .width(130.dp)
                    .alpha(alpha),
            )
        }
    }
}

@Composable
private fun QuickActionsRow(
    onNavigateToProfile: () -> Unit,
    onContinueCourse: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToForum: () -> Unit,
    onNavigateToCertificate: () -> Unit,
) {
    data class QuickAction(val icon: ImageVector, val label: String, val onClick: () -> Unit)

    val actions = listOf(
        QuickAction(Icons.Rounded.PlayCircle, "Continuar", onContinueCourse),
        QuickAction(Icons.Rounded.School, "Quizzes", onNavigateToQuizzes),
        QuickAction(Icons.Rounded.Forum, "Foros", onNavigateToForum),
        QuickAction(Icons.Rounded.EmojiEvents, "Certificados", onNavigateToCertificate),
        QuickAction(Icons.Rounded.Person, "Perfil", onNavigateToProfile),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DojoLearnDimens.ScreenPadding)
            .padding(bottom = DojoLearnDimens.SpacingLg),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        actions.forEach { action ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(DojoLearnDimens.IconSizeLg)
                        .background(DojoLearnColors.AccentSoft, CircleShape)
                        .clickable(onClick = action.onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.label,
                        tint = DojoLearnColors.AccentLight,
                        modifier = Modifier.size(DojoLearnDimens.IconSizeSm),
                    )
                }
                Spacer(Modifier.height(DojoLearnDimens.SpacingXs))
                Text(
                    text = action.label,
                    style = DojoLearnTypography.labelSmall,
                    color = DojoLearnColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun ProgressOverview(
    overallProgress: Float,
    stats: DashboardStats,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DojoLearnDimens.ScreenPadding)
            .padding(bottom = DojoLearnDimens.SpacingLg)
            .background(DojoLearnColors.BackgroundCard, DojoLearnShapes.large)
            .padding(DojoLearnDimens.CardPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingXxl),
    ) {
        Box(contentAlignment = Alignment.Center) {
            ProgressRing(percentage = overallProgress)
            Text(
                text = "${overallProgress.toInt()}%",
                style = DojoLearnTypography.titleMedium,
                color = DojoLearnColors.TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingXs)) {
            Text(
                text = "Progreso general",
                style = DojoLearnTypography.titleMedium,
                color = DojoLearnColors.TextPrimary,
            )
            Text(
                text = "${stats.inProgressCount} cursos en progreso",
                style = DojoLearnTypography.bodySmall,
                color = DojoLearnColors.TextSecondary,
            )
            Text(
                text = "${stats.completedCount} cursos completados",
                style = DojoLearnTypography.bodySmall,
                color = DojoLearnColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun TabSelector(
    activeTab: DashboardTab,
    onTabSelected: (DashboardTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DojoLearnDimens.ScreenPadding)
            .padding(bottom = DojoLearnDimens.SpacingLg)
            .background(DojoLearnColors.BackgroundSurface, DojoLearnShapes.medium)
            .padding(DojoLearnDimens.SpacingXs),
    ) {
        DashboardTab.entries.forEach { tab ->
            val isActive = tab == activeTab
            val tabBg by animateColorAsState(
                targetValue = if (isActive) DojoLearnColors.Accent else Color.Transparent,
                animationSpec = tween(250),
                label = "tab_bg",
            )
            val tabTextColor by animateColorAsState(
                targetValue = if (isActive) Color.White else DojoLearnColors.TextSecondary,
                animationSpec = tween(250),
                label = "tab_text",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(color = tabBg, shape = DojoLearnShapes.medium)
                    .clickable { onTabSelected(tab) }
                    .padding(vertical = DojoLearnDimens.SpacingSm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    style = DojoLearnTypography.labelMedium,
                    color = tabTextColor,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

