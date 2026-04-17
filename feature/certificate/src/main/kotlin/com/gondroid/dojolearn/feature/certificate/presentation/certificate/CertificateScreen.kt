package com.gondroid.dojolearn.feature.certificate.presentation.certificate

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.components.DojoLearnCard
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateFile
import com.gondroid.dojolearn.feature.certificate.domain.model.DownloadUrl

@Composable
fun CertificateRoute(
    subscriptionId: Int,
    courseName: String,
    onBack: () -> Unit,
    viewModel: CertificateViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(subscriptionId) {
        viewModel.checkEligibility(subscriptionId)
    }

    LaunchedEffect(uiState.downloadUrl) {
        val url = uiState.downloadUrl?.fileUrl ?: return@LaunchedEffect
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }

    CertificateScreen(
        courseName = courseName,
        uiState = uiState,
        onBack = onBack,
        onGenerate = { viewModel.generateCertificate(subscriptionId) },
        onDownload = { hash -> viewModel.fetchDownloadUrl(hash) },
    )
}

@Composable
fun CertificateScreen(
    courseName: String,
    uiState: CertificateUiState,
    onBack: () -> Unit,
    onGenerate: () -> Unit,
    onDownload: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DojoLearnColors.Background)
            .systemBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = DojoLearnDimens.SpacingMd,
                    vertical = DojoLearnDimens.SpacingSm,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = DojoLearnColors.TextPrimary,
                )
            }
            Text(
                text = "Certificado",
                style = DojoLearnTypography.titleLarge.copy(color = DojoLearnColors.TextPrimary),
                modifier = Modifier.padding(start = DojoLearnDimens.SpacingSm),
            )
        }

        when {
            uiState.isCheckingEligibility -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = DojoLearnColors.Accent)
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = DojoLearnDimens.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingLg),
                ) {
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))

                    // Course name header
                    Text(
                        text = courseName,
                        style = DojoLearnTypography.headlineSmall.copy(
                            color = DojoLearnColors.TextPrimary,
                        ),
                    )

                    // Error banner
                    if (uiState.error != null) {
                        DojoLearnErrorBanner(message = uiState.error)
                    }

                    if (!uiState.isEligible) {
                        // Not eligible state
                        DojoLearnCard(accentColor = DojoLearnColors.Amber) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = DojoLearnColors.Amber,
                                    modifier = Modifier.size(DojoLearnDimens.IconSizeLg),
                                )
                                Text(
                                    text = "No elegible aún",
                                    style = DojoLearnTypography.titleLarge.copy(
                                        color = DojoLearnColors.TextPrimary,
                                    ),
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = "Debes completar el 100% del curso para obtener tu certificado.",
                                    style = DojoLearnTypography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else if (uiState.certificate == null) {
                        // Eligible, no certificate yet
                        DojoLearnCard(accentColor = DojoLearnColors.Accent) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = DojoLearnColors.Accent,
                                    modifier = Modifier.size(DojoLearnDimens.IconSizeLg),
                                )
                                Text(
                                    text = "¡Felicitaciones!",
                                    style = DojoLearnTypography.titleLarge.copy(
                                        color = DojoLearnColors.TextPrimary,
                                    ),
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = "Has completado el curso. Genera tu certificado oficial ahora.",
                                    style = DojoLearnTypography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        DojoLearnGradientButton(
                            text = if (uiState.isGenerating) "Generando..." else "Generar certificado",
                            gradient = DojoLearnColors.AccentGradient,
                            onClick = onGenerate,
                            enabled = !uiState.isGenerating,
                        )
                    } else {
                        // Certificate available
                        CertificateCard(certificate = uiState.certificate)

                        DojoLearnGradientButton(
                            text = if (uiState.isFetchingDownloadUrl) "Obteniendo enlace..." else "Descargar PDF",
                            gradient = DojoLearnColors.SuccessGradient,
                            onClick = { onDownload(uiState.certificate.hash) },
                            enabled = !uiState.isFetchingDownloadUrl,
                        )
                    }

                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))
                }
            }
        }
    }
}

@Composable
private fun CertificateCard(
    certificate: CertificateFile,
    modifier: Modifier = Modifier,
) {
    DojoLearnCard(
        modifier = modifier,
        accentColor = DojoLearnColors.Accent,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = DojoLearnColors.Accent,
                modifier = Modifier.size(DojoLearnDimens.IconSizeMd),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = certificate.name,
                    style = DojoLearnTypography.titleMedium.copy(
                        color = DojoLearnColors.TextPrimary,
                    ),
                )
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXs))
                Text(
                    text = certificate.number,
                    style = DojoLearnTypography.bodySmall.copy(
                        color = DojoLearnColors.TextSecondary,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CertificateDetail(label = "Número", value = certificate.number)
            CertificateDetail(label = "Año", value = certificate.year.toString())
        }
    }
}

@Composable
private fun CertificateDetail(
    label: String,
    value: String,
) {
    Column {
        Text(
            text = label,
            style = DojoLearnTypography.labelSmall,
        )
        Text(
            text = value,
            style = DojoLearnTypography.labelMedium.copy(
                color = DojoLearnColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

// Previews

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun CertificateScreenEligibleWithCertificatePreview() {
    DojoLearnTheme {
        CertificateScreen(
            courseName = "Fundamentos de Kotlin",
            uiState = CertificateUiState(
                isEligible = true,
                certificate = CertificateFile(
                    id = 2001,
                    name = "Certificado - Fundamentos de Kotlin",
                    hash = "cert_hash_abc123",
                    courseId = 5,
                    number = "CERT-2025-0042",
                    year = 2025,
                    fileName = "certificado_fundamentos_kotlin.pdf",
                ),
            ),
            onBack = {},
            onGenerate = {},
            onDownload = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun CertificateScreenEligibleNoCertificatePreview() {
    DojoLearnTheme {
        CertificateScreen(
            courseName = "Fundamentos de Kotlin",
            uiState = CertificateUiState(isEligible = true),
            onBack = {},
            onGenerate = {},
            onDownload = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun CertificateScreenNotEligiblePreview() {
    DojoLearnTheme {
        CertificateScreen(
            courseName = "Fundamentos de Kotlin",
            uiState = CertificateUiState(isEligible = false),
            onBack = {},
            onGenerate = {},
            onDownload = {},
        )
    }
}
