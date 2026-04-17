package com.gondroid.dojolearn.feature.forum.presentation.forum

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.gondroid.dojolearn.core.ui.components.DojoLearnTextField
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationMessage
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationUser

@Composable
fun ConversationDetailRoute(
    conversationUuid: String,
    conversationSubject: String?,
    onBack: () -> Unit,
    viewModel: ForumViewModel = hiltViewModel(),
) {
    val uiState by viewModel.detailState.collectAsStateWithLifecycle()

    LaunchedEffect(conversationUuid) { viewModel.loadMessages(conversationUuid) }

    ConversationDetailScreen(
        subject = conversationSubject,
        uiState = uiState,
        onBack = onBack,
        onReplyTextChange = viewModel::onReplyTextChange,
        onSendMessage = viewModel::sendMessage,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationDetailScreen(
    subject: String?,
    uiState: ConversationDetailUiState,
    onBack: () -> Unit,
    onReplyTextChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = subject ?: "Conversaci\u00f3n",
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                .padding(innerPadding)
                .imePadding(),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(
                        color = DojoLearnColors.Accent,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    uiState.error != null -> DojoLearnErrorBanner(message = uiState.error)
                    uiState.messages.isEmpty() -> Text(
                        text = "No hay mensajes a\u00fan",
                        style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                        modifier = Modifier.align(Alignment.Center),
                    )
                    else -> LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(DojoLearnDimens.ScreenPadding),
                        verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
                    ) {
                        items(uiState.messages, key = { it.id }) { message ->
                            MessageBubble(message = message)
                        }
                    }
                }
            }

            if (uiState.sendError != null) {
                DojoLearnErrorBanner(message = uiState.sendError)
            }

            if (uiState.conversation == null || uiState.conversation.canReply) {
                Surface(
                    color = DojoLearnColors.BackgroundSurface,
                    tonalElevation = 4.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = DojoLearnDimens.SpacingLg, vertical = DojoLearnDimens.SpacingSm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingSm),
                    ) {
                        DojoLearnTextField(
                            value = uiState.replyText,
                            onValueChange = onReplyTextChange,
                            label = "Escribe un mensaje...",
                            modifier = Modifier.weight(1f),
                        )
                        if (uiState.isSending) {
                            CircularProgressIndicator(
                                color = DojoLearnColors.Accent,
                                modifier = Modifier.size(DojoLearnDimens.IconSizeSm),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            IconButton(
                                onClick = onSendMessage,
                                enabled = uiState.replyText.isNotBlank(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Send,
                                    contentDescription = "Enviar mensaje",
                                    tint = if (uiState.replyText.isNotBlank()) DojoLearnColors.Accent
                                           else DojoLearnColors.TextMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ConversationMessage) {
    val isTeacher = message.sendBy.role == "teacher"
    val bubbleColor = if (isTeacher) DojoLearnColors.AccentSoft else DojoLearnColors.BackgroundCard
    val timeText = formatPublishedAt(message.publishedAt)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isTeacher) Alignment.Start else Alignment.End,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingXs),
            modifier = Modifier.padding(bottom = 2.dp),
        ) {
            Text(
                text = message.sendBy.name,
                style = DojoLearnTypography.labelSmall.copy(color = DojoLearnColors.TextSecondary),
            )
            Box(
                modifier = Modifier
                    .background(
                        color = if (isTeacher) DojoLearnColors.Accent.copy(alpha = 0.15f)
                                else DojoLearnColors.TextMuted.copy(alpha = 0.15f),
                        shape = DojoLearnShapes.small,
                    )
                    .padding(horizontal = DojoLearnDimens.SpacingXs, vertical = 1.dp),
            ) {
                Text(
                    text = if (isTeacher) "Profesor" else "Estudiante",
                    style = DojoLearnTypography.labelSmall.copy(
                        color = if (isTeacher) DojoLearnColors.Accent else DojoLearnColors.TextMuted,
                    ),
                )
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(color = bubbleColor, shape = DojoLearnShapes.medium)
                .padding(DojoLearnDimens.SpacingMd),
        ) {
            Column {
                Text(
                    text = message.content,
                    style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextPrimary),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeText,
                    style = DojoLearnTypography.labelSmall,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}

private fun formatPublishedAt(publishedAt: String): String {
    return try {
        val timePart = publishedAt.substringAfter("T").substringBefore(".")
        timePart.substring(0, 5)
    } catch (e: Exception) {
        publishedAt
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun ConversationDetailScreenPreview() {
    val teacherUser = ConversationUser(id = 50, name = "Ana Garc\u00eda", avatar = null, role = "teacher")
    val studentUser = ConversationUser(id = 101, name = "Pedro S\u00e1nchez", avatar = null, role = "student")
    val fakeMessages = listOf(
        ConversationMessage(
            id = 1, uuid = "msg-1",
            subject = "Bienvenidos",
            content = "Hola a todos, bienvenidos al m\u00f3dulo.",
            classification = "general",
            publishedAt = "2026-03-01T10:00:00.000Z",
            sendBy = teacherUser,
        ),
        ConversationMessage(
            id = 2, uuid = "msg-2",
            subject = null,
            content = "Gracias profesora, tengo una duda sobre coroutines.",
            classification = "question",
            publishedAt = "2026-03-01T10:15:00.000Z",
            sendBy = studentUser,
        ),
    )
    val fakeConversation = Conversation(
        id = 1, uuid = "conv-1", courseId = 10,
        isBroadcast = false, canReply = true, toSupport = false,
        createdBy = teacherUser,
        firstMessage = fakeMessages.first(),
    )
    DojoLearnTheme {
        ConversationDetailScreen(
            subject = fakeConversation.firstMessage.subject,
            uiState = ConversationDetailUiState(
                conversation = fakeConversation,
                messages = fakeMessages,
            ),
            onBack = {},
            onReplyTextChange = {},
            onSendMessage = {},
        )
    }
}
