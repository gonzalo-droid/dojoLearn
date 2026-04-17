package com.gondroid.dojolearn.feature.course.presentation.coursedetail

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.gondroid.dojolearn.core.ui.components.DojoLearnCard
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.course.domain.model.CourseDetail
import com.gondroid.dojolearn.feature.course.domain.model.CourseFile
import com.gondroid.dojolearn.feature.course.domain.model.CourseGroup
import com.gondroid.dojolearn.feature.course.domain.model.Teacher
import com.gondroid.dojolearn.feature.course.domain.model.Topic

@Composable
fun CourseDetailRoute(
    onBack: () -> Unit,
    onNavigateToTopic: (topicId: Int, courseId: Int) -> Unit,
    viewModel: CourseDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CourseDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onTabSelected = viewModel::selectTab,
        onToggleModule = viewModel::toggleModule,
        onTopicClick = onNavigateToTopic,
        onRetry = viewModel::loadAll,
    )
}

@Composable
fun CourseDetailScreen(
    uiState: CourseDetailUiState,
    onBack: () -> Unit,
    onTabSelected: (CourseDetailTab) -> Unit,
    onToggleModule: (Int) -> Unit,
    onTopicClick: (topicId: Int, courseId: Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = CourseDetailTab.entries

    Box(modifier = modifier.fillMaxSize().background(DojoLearnColors.Background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = DojoLearnDimens.Spacing4xl),
        ) {
            item {
                CourseHeaderItem(
                    courseDetail = uiState.courseDetail,
                    onBack = onBack,
                )
            }

            item {
                TabRowItem(
                    tabs = tabs,
                    activeTab = uiState.activeTab,
                    onTabSelected = onTabSelected,
                )
            }

            if (uiState.error != null) {
                item {
                    DojoLearnErrorBanner(
                        message = uiState.error,
                        modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding, vertical = DojoLearnDimens.SpacingMd),
                    )
                }
            }

            when (uiState.activeTab) {
                CourseDetailTab.Temario -> {
                    val modules = uiState.topics.filter { it.parentId == null }
                    items(modules, key = { it.id }) { module ->
                        ModuleItem(
                            module = module,
                            isExpanded = module.id in uiState.expandedModuleIds,
                            onToggleModule = onToggleModule,
                            onTopicClick = onTopicClick,
                        )
                    }
                }

                CourseDetailTab.Info -> {
                    item {
                        InfoTabContent(courseDetail = uiState.courseDetail)
                    }
                }

                CourseDetailTab.Documentos -> {
                    items(uiState.files, key = { it.id }) { file ->
                        FileItem(
                            file = file,
                            modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding, vertical = DojoLearnDimens.SpacingXs),
                        )
                    }
                }
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = DojoLearnColors.Accent,
            )
        }
    }
}

@Composable
private fun CourseHeaderItem(
    courseDetail: CourseDetail?,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        AsyncImage(
            model = courseDetail?.mainImageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                    )
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = DojoLearnDimens.ScreenPadding, vertical = DojoLearnDimens.SpacingMd),
        ) {
            if (courseDetail != null) {
                Text(
                    text = courseDetail.title,
                    style = DojoLearnTypography.headlineMedium.copy(color = Color.White),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXs))
                Text(
                    text = "${courseDetail.ratingAverage} \u2605 (${courseDetail.ratingCount} opiniones)",
                    style = DojoLearnTypography.bodySmall.copy(color = DojoLearnColors.Amber),
                )
            }
        }

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding(),
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Volver",
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun TabRowItem(
    tabs: List<CourseDetailTab>,
    activeTab: CourseDetailTab,
    onTabSelected: (CourseDetailTab) -> Unit,
) {
    val selectedIndex = tabs.indexOf(activeTab)

    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = DojoLearnColors.Background,
        contentColor = DojoLearnColors.TextPrimary,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                color = DojoLearnColors.Accent,
            )
        },
        divider = {
            HorizontalDivider(color = DojoLearnColors.Border)
        },
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == activeTab
            Tab(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        text = tab.name,
                        style = DojoLearnTypography.labelMedium.copy(
                            color = if (isSelected) DojoLearnColors.Accent else DojoLearnColors.TextSecondary,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun ModuleItem(
    module: Topic,
    isExpanded: Boolean,
    onToggleModule: (Int) -> Unit,
    onTopicClick: (topicId: Int, courseId: Int) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleModule(module.id) }
                .padding(horizontal = DojoLearnDimens.ScreenPadding, vertical = DojoLearnDimens.SpacingMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = DojoLearnColors.TextSecondary,
                modifier = Modifier.size(DojoLearnDimens.IconSizeSm),
            )
            Spacer(modifier = Modifier.width(DojoLearnDimens.SpacingSm))
            Text(
                text = module.title,
                style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                modifier = Modifier.weight(1f),
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column {
                module.children.forEach { child ->
                    TopicChildItem(
                        topic = child,
                        onTopicClick = onTopicClick,
                    )
                }
            }
        }

        HorizontalDivider(
            color = DojoLearnColors.Border,
            modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding),
        )
    }
}

@Composable
private fun TopicChildItem(
    topic: Topic,
    onTopicClick: (topicId: Int, courseId: Int) -> Unit,
) {
    val (icon, tint) = when (topic.type) {
        "html" -> Icons.Rounded.Article to DojoLearnColors.Success
        "document" -> Icons.Rounded.Description to DojoLearnColors.Amber
        else -> Icons.Rounded.PlayCircle to DojoLearnColors.Accent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTopicClick(topic.id, topic.courseId) }
            .padding(
                start = DojoLearnDimens.ScreenPadding + DojoLearnDimens.IconSizeSm + DojoLearnDimens.SpacingSm,
                end = DojoLearnDimens.ScreenPadding,
                top = DojoLearnDimens.SpacingSm,
                bottom = DojoLearnDimens.SpacingSm,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(DojoLearnDimens.IconSizeSm),
        )
        Spacer(modifier = Modifier.width(DojoLearnDimens.SpacingSm))
        Text(
            text = topic.title,
            style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextPrimary),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun InfoTabContent(courseDetail: CourseDetail?) {
    if (courseDetail == null) return

    val allTeachers = courseDetail.groups.flatMap { it.teachers }.distinctBy { it.id }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = DojoLearnDimens.SpacingLg),
    ) {
        if (allTeachers.isNotEmpty()) {
            Text(
                text = "Docentes",
                style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding),
            )
            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
            LazyRow(
                contentPadding = PaddingValues(horizontal = DojoLearnDimens.ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingLg),
            ) {
                items(allTeachers, key = { it.id }) { teacher ->
                    TeacherAvatarItem(teacher = teacher)
                }
            }
            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))
        }

        InfoRow(label = "Metodolog\u00eda", value = courseDetail.methodology)

        HorizontalDivider(
            color = DojoLearnColors.Border,
            modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding, vertical = DojoLearnDimens.SpacingMd),
        )

        InfoRow(label = "Duraci\u00f3n", value = courseDetail.duration)

        HorizontalDivider(
            color = DojoLearnColors.Border,
            modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding, vertical = DojoLearnDimens.SpacingMd),
        )

        Text(
            text = "Beneficios",
            style = DojoLearnTypography.labelMedium.copy(color = DojoLearnColors.TextMuted),
            modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding),
        )
        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXs))
        AndroidView(
            factory = { context ->
                android.widget.TextView(context).apply {
                    setTextColor(android.graphics.Color.parseColor("#8892B0"))
                    textSize = 14f
                }
            },
            update = { textView ->
                textView.text = HtmlCompat.fromHtml(
                    courseDetail.benefits,
                    HtmlCompat.FROM_HTML_MODE_COMPACT,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DojoLearnDimens.ScreenPadding),
        )
    }
}

@Composable
private fun TeacherAvatarItem(teacher: Teacher) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = teacher.avatar,
            contentDescription = teacher.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(DojoLearnDimens.AvatarSizeMd)
                .clip(CircleShape)
                .background(DojoLearnColors.BackgroundCard),
        )
        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXs))
        Text(
            text = teacher.name,
            style = DojoLearnTypography.labelSmall.copy(color = DojoLearnColors.TextSecondary),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DojoLearnDimens.ScreenPadding),
    ) {
        Text(
            text = label,
            style = DojoLearnTypography.labelMedium.copy(color = DojoLearnColors.TextMuted),
        )
        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXs))
        Text(
            text = value,
            style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
        )
    }
}

@Composable
private fun FileItem(
    file: CourseFile,
    modifier: Modifier = Modifier,
) {
    val sizeKb = file.sizeBytes / 1024

    DojoLearnCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = null,
                tint = DojoLearnColors.Accent,
                modifier = Modifier.size(DojoLearnDimens.IconSizeMd),
            )
            Spacer(modifier = Modifier.width(DojoLearnDimens.SpacingMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${sizeKb} KB",
                    style = DojoLearnTypography.labelSmall,
                )
            }
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Descargar",
                    tint = DojoLearnColors.Accent,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun CourseDetailScreenPreview() {
    DojoLearnTheme {
        CourseDetailScreen(
            uiState = CourseDetailUiState(
                courseDetail = CourseDetail(
                    id = 1,
                    title = "Kotlin Avanzado para Android",
                    descriptionShort = "Aprende Kotlin avanzado",
                    descriptionLarge = "Curso completo de Kotlin para desarrollo Android profesional.",
                    mainImageUrl = "",
                    category = "Desarrollo",
                    lessonsCount = 42,
                    studentsCount = 850,
                    duration = "40 horas",
                    modality = "Online",
                    methodology = "Clases grabadas + ejercicios pr\u00e1cticos",
                    ratingAverage = 4.8f,
                    ratingCount = 120,
                    groups = listOf(
                        CourseGroup(
                            id = 1,
                            name = "Grupo A",
                            startDate = "2025-01-01",
                            endDate = "2025-06-01",
                            teachers = listOf(
                                Teacher(id = 1, name = "Ana G\u00f3mez", avatar = "", role = "Instructora"),
                            ),
                        )
                    ),
                    benefits = "<ul><li>Domina Coroutines</li><li>Flow avanzado</li></ul>",
                    syllabusLink = null,
                ),
                topics = listOf(
                    Topic(
                        id = 10,
                        courseId = 1,
                        parentId = null,
                        title = "M\u00f3dulo 1: Fundamentos",
                        order = 1,
                        type = "module",
                        children = listOf(
                            Topic(id = 11, courseId = 1, parentId = 10, title = "Introducci\u00f3n a Kotlin", order = 1, type = "video", children = emptyList()),
                            Topic(id = 12, courseId = 1, parentId = 10, title = "Variables y tipos", order = 2, type = "html", children = emptyList()),
                        ),
                    )
                ),
                expandedModuleIds = setOf(10),
                files = listOf(
                    CourseFile(id = 1, name = "Syllabus Kotlin", hash = "abc123", fileName = "syllabus.pdf", mimeType = "application/pdf", sizeBytes = 204800),
                ),
            ),
            onBack = {},
            onTabSelected = {},
            onToggleModule = {},
            onTopicClick = { _, _ -> },
            onRetry = {},
        )
    }
}
