package com.gondroid.dojolearn.feature.profile.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.gondroid.dojolearn.core.ui.components.DojoLearnCard
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.components.DojoLearnTag
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.profile.domain.model.UserPlan
import com.gondroid.dojolearn.feature.profile.domain.model.UserProfile

@Composable
fun ProfileRoute(
    onBack: () -> Unit,
    onNavigateToEdit: () -> Unit,
    onNavigateToPayments: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(
        uiState = uiState,
        onBack = onBack,
        onNavigateToEdit = onNavigateToEdit,
        onNavigateToPayments = onNavigateToPayments,
        onRetry = viewModel::load,
    )
}

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onBack: () -> Unit,
    onNavigateToEdit: () -> Unit,
    onNavigateToPayments: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DojoLearnColors.Background),
    ) {
        if (uiState.isLoading && uiState.profile == null) {
            CircularProgressIndicator(
                color = DojoLearnColors.Accent,
                modifier = Modifier.align(Alignment.Center),
            )
        } else if (uiState.error != null && uiState.profile == null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(DojoLearnDimens.ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DojoLearnErrorBanner(message = uiState.error)
                TextButton(onClick = onRetry) {
                    Text(
                        text = "Reintentar",
                        style = DojoLearnTypography.labelLarge.copy(color = DojoLearnColors.AccentLight),
                    )
                }
            }
        } else {
            val profile = uiState.profile
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DojoLearnColors.AccentGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .statusBarsPadding()
                                .padding(start = DojoLearnDimens.SpacingXs),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White,
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingSm),
                            modifier = Modifier.statusBarsPadding().padding(
                                vertical = DojoLearnDimens.SpacingSm,
                            ),
                        ) {
                            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))
                            AsyncImage(
                                model = profile?.avatarUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(DojoLearnColors.AccentSoft),
                            )
                            Text(
                                text = profile?.name.orEmpty(),
                                style = DojoLearnTypography.headlineMedium.copy(color = Color.White),
                            )
                            Text(
                                text = profile?.email.orEmpty(),
                                style = DojoLearnTypography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.7f),
                                ),
                            )
                            if (profile?.plan != null) {
                                DojoLearnTag(
                                    text = profile.plan.name,
                                    backgroundColor = DojoLearnColors.AmberSoft,
                                    textColor = DojoLearnColors.Amber,
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = DojoLearnDimens.ScreenPadding,
                                vertical = DojoLearnDimens.SpacingLg,
                            ),
                    ) {
                        DojoLearnGradientButton(
                            text = "Editar perfil",
                            gradient = DojoLearnColors.AccentGradient,
                            onClick = onNavigateToEdit,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(DojoLearnDimens.SpacingMd))
                        OutlinedButton(
                            onClick = onNavigateToPayments,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            border = BorderStroke(1.dp, DojoLearnColors.Border),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DojoLearnColors.TextSecondary,
                            ),
                        ) {
                            Text(text = "Pagos")
                        }
                    }
                }

                if (profile != null) {
                    item {
                        DojoLearnCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = DojoLearnDimens.ScreenPadding,
                                    vertical = DojoLearnDimens.SpacingSm,
                                ),
                        ) {
                            Text(
                                text = "Datos personales",
                                style = DojoLearnTypography.titleMedium.copy(
                                    color = DojoLearnColors.TextPrimary,
                                ),
                            )
                            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                            InfoRow(label = "Nombre", value = profile.name)
                            InfoRow(label = "Email", value = profile.email)
                            InfoRow(
                                label = "Tel\u00e9fono",
                                value = "${profile.phoneCode} ${profile.phone}",
                            )
                            InfoRow(
                                label = "Documento",
                                value = "${profile.documentType}: ${profile.documentNumber}",
                            )
                            InfoRow(label = "Pa\u00eds", value = profile.country)
                            InfoRow(label = "Direcci\u00f3n", value = profile.address)
                            InfoRow(label = "G\u00e9nero", value = profile.gender)
                            InfoRow(label = "Nacimiento", value = profile.dateOfBirth)
                        }
                    }

                    if (profile.plan != null) {
                        item {
                            DojoLearnCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = DojoLearnDimens.ScreenPadding,
                                        vertical = DojoLearnDimens.SpacingSm,
                                    ),
                            ) {
                                Text(
                                    text = "Mi plan",
                                    style = DojoLearnTypography.titleMedium.copy(
                                        color = DojoLearnColors.TextPrimary,
                                    ),
                                )
                                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))
                                Text(
                                    text = profile.plan.name,
                                    style = DojoLearnTypography.titleMedium.copy(
                                        color = DojoLearnColors.AccentLight,
                                    ),
                                )
                                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))
                                profile.plan.features.forEach { feature ->
                                    Row(
                                        modifier = Modifier.padding(vertical = DojoLearnDimens.SpacingXs),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "\u2713 $feature",
                                            style = DojoLearnTypography.bodySmall.copy(
                                                color = DojoLearnColors.Success,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .height(DojoLearnDimens.SpacingXxl),
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = DojoLearnDimens.SpacingXs),
    ) {
        Text(
            text = label,
            style = DojoLearnTypography.bodySmall.copy(color = DojoLearnColors.TextMuted),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextPrimary),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun ProfileScreenPreview() {
    DojoLearnTheme {
        ProfileScreen(
            uiState = ProfileUiState(
                profile = UserProfile(
                    id = 101,
                    name = "Carlos Mendoza Rivera",
                    firstName = "Carlos",
                    lastName = "Mendoza",
                    secondLastName = "Rivera",
                    email = "carlos@example.com",
                    phone = "987654321",
                    phoneCode = "+51",
                    documentType = "DNI",
                    documentNumber = "12345678",
                    gender = "Masculino",
                    dateOfBirth = "1990-05-15",
                    address = "Av. Los \u00c1lamos 123",
                    country = "Per\u00fa",
                    avatarUrl = null,
                    role = "student",
                    plan = UserPlan(
                        id = 2,
                        name = "Pro",
                        description = "Plan Pro",
                        features = listOf("quizzes", "forums", "certificates"),
                    ),
                ),
            ),
            onNavigateToEdit = {},
            onBack = {},
            onNavigateToPayments = {},
            onRetry = {},
        )
    }
}
