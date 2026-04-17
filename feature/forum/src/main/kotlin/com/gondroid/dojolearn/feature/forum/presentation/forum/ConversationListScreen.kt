package com.gondroid.dojolearn.feature.forum.presentation.forum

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationMessage
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationUser

@Composable
fun ConversationListRoute(
    courseId: Int,
    onBack: () -> Unit,
    onConversationSelected: (Conversation) -> Unit,
    viewModel: ForumViewModel = hiltViewModel(),
) {
    val uiState by viewModel.listState.collectAsStateWithLifecycle()

    LaunchedEffect(courseId) { viewModel.loadConversations(courseId) }

    ConversationListScreen(
        uiState = uiState,
        onBack = onBack,
        onConversationSelected = onConversationSelected,
        onTabSelected = viewModel::selectTab,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationListScreen(
    uiState: ConversationListUiState,
    onBack: () -> Unit,
    onConversationSelected: (Conversation) -> Unit,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf("Curso", "Soporte")
    val conversations = if (uiState.selectedTab == 0) uiState.courseConversations else uiState.supportConversations

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Foro",
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = DojoLearnColors.TextPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DojoLearnColors.BackgroundSurface),
            )
        },
        containerColor = DojoLearnColors.Background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(
                selectedTabIndex = uiState.selectedTab,
                containerColor = DojoLearnColors.BackgroundSurface,
                contentColor = DojoLearnColors.Accent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                        color = DojoLearnColors.Accent,
                    )
                },
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.selectedTab == index,
                        onClick = { onTabSelected(index) },
                        text = {
                            Text(
                                text = title,
                                style = DojoLearnTypography.labelLarge.copy(
                                    color = if (uiState.selectedTab == index) DojoLearnColors.Accent else DojoLearnColors.TextMuted,
                                ),
                            )
                        },
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(
                        color = DojoLearnColors.Accent,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    uiState.error != null -> DojoLearnErrorBanner(message = uiState.error)
                    conversations.isEmpty() -> Text(
                        text = "No hay conversaciones disponibles",
                        style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                        modifier = Modifier.align(Alignment.Center),
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(DojoLearnDimens.ScreenPadding),
                        verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
                    ) {
                        items(conversations, key = { it.id }) { conversation ->
                            ConversationCard(
                                conversation = conversation,
                                onClick = { onConversationSelected(conversation) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationCard(
    conversation: Conversation,
    onClick: () -> Unit,
) {
    val isTeacher = conversation.firstMessage.sendBy.role == "teacher"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = DojoLearnShapes.medium,
        colors = CardDefaults.cardColors(containerColor = DojoLearnColors.BackgroundCard),
    ) {
        Column(modifier = Modifier.padding(DojoLearnDimens.SpacingLg)) {
            conversation.firstMessage.subject?.let { subject ->
                Text(
                    text = subject,
                    style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXs))
            }

            Text(
                text = conversation.firstMessage.content,
                style = DojoLearnTypography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = conversation.firstMessage.sendBy.name,
                    style = DojoLearnTypography.labelMedium.copy(color = DojoLearnColors.TextSecondary),
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isTeacher) DojoLearnColors.Accent.copy(alpha = 0.15f)
                                    else DojoLearnColors.TextMuted.copy(alpha = 0.15f),
                            shape = DojoLearnShapes.small,
                        )
                        .padding(horizontal = DojoLearnDimens.SpacingSm, vertical = 2.dp),
                ) {
                    Text(
                        text = if (isTeacher) "Profesor" else "Estudiante",
                        style = DojoLearnTypography.labelSmall.copy(
                            color = if (isTeacher) DojoLearnColors.Accent else DojoLearnColors.TextMuted,
                        ),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun ConversationListScreenPreview() {
    val fakeUser = ConversationUser(id = 1, name = "Ana Garc\u00eda", avatar = null, role = "teacher")
    val fakeMsg = ConversationMessage(
        id = 1, uuid = "uuid-1",
        subject = "Bienvenidos al curso",
        content = "Hola a todos, bienvenidos al m\u00f3dulo de Kotlin avanzado.",
        classification = "general",
        publishedAt = "2026-03-01T10:00:00.000Z",
        sendBy = fakeUser,
    )
    val fakeConversation = Conversation(
        id = 1, uuid = "conv-1", courseId = 10,
        isBroadcast = false, canReply = true, toSupport = false,
        createdBy = fakeUser, firstMessage = fakeMsg,
    )
    DojoLearnTheme {
        ConversationListScreen(
            uiState = ConversationListUiState(
                courseConversations = listOf(fakeConversation),
                selectedTab = 0,
            ),
            onBack = {},
            onConversationSelected = {},
            onTabSelected = {},
        )
    }
}
