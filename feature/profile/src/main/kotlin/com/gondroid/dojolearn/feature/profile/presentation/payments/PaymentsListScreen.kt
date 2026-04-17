package com.gondroid.dojolearn.feature.profile.presentation.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.components.DojoLearnCard
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnTag
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.profile.domain.model.Payment
import com.gondroid.dojolearn.feature.profile.domain.model.PaymentItem

@Composable
fun PaymentsListRoute(
    onBack: () -> Unit,
    viewModel: PaymentsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PaymentsListScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::load,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsListScreen(
    uiState: PaymentsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Historial de pagos",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DojoLearnColors.BackgroundSurface,
                ),
            )
        },
        containerColor = DojoLearnColors.Background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = DojoLearnDimens.Spacing4xl),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = DojoLearnColors.Accent)
                    }
                }
            }

            if (uiState.error != null) {
                item {
                    Column(
                        modifier = Modifier.padding(DojoLearnDimens.ScreenPadding),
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
                }
            }

            items(uiState.payments) { payment ->
                PaymentCard(payment = payment)
            }

            item {
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))
            }
        }
    }
}

@Composable
private fun PaymentCard(payment: Payment) {
    DojoLearnCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = DojoLearnDimens.ScreenPadding,
                vertical = DojoLearnDimens.SpacingSm,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "${payment.currency} ${payment.amount}",
                    style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                )
                Text(
                    text = payment.createdAt.take(10),
                    style = DojoLearnTypography.bodySmall.copy(color = DojoLearnColors.TextMuted),
                )
            }
            DojoLearnTag(
                text = if (payment.status == "completed") "Completado" else payment.status.replaceFirstChar { it.uppercase() },
                backgroundColor = if (payment.status == "completed") DojoLearnColors.SuccessSoft else DojoLearnColors.AmberSoft,
                textColor = if (payment.status == "completed") DojoLearnColors.Success else DojoLearnColors.Amber,
            )
        }
        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))
        payment.items.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = DojoLearnDimens.SpacingXs),
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    modifier = Modifier.size(DojoLearnDimens.IconSizeSm),
                    tint = DojoLearnColors.TextMuted,
                )
                Spacer(modifier = Modifier.width(DojoLearnDimens.SpacingXs))
                Text(
                    text = item.name,
                    style = DojoLearnTypography.bodySmall.copy(color = DojoLearnColors.TextSecondary),
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun PaymentsListScreenPreview() {
    DojoLearnTheme {
        PaymentsListScreen(
            uiState = PaymentsUiState(
                payments = listOf(
                    Payment(
                        id = 7001,
                        amount = 299.00,
                        currency = "USD",
                        status = "completed",
                        description = "Suscripci\u00f3n Pro",
                        createdAt = "2026-01-15T10:00:00Z",
                        items = listOf(
                            PaymentItem(
                                name = "Desarrollo Android con Kotlin",
                                amount = 299.00,
                                currency = "USD",
                            ),
                        ),
                    ),
                    Payment(
                        id = 7002,
                        amount = 149.00,
                        currency = "USD",
                        status = "pending",
                        description = "Suscripci\u00f3n B\u00e1sica",
                        createdAt = "2026-02-20T08:30:00Z",
                        items = listOf(
                            PaymentItem(
                                name = "Jetpack Compose Avanzado",
                                amount = 149.00,
                                currency = "USD",
                            ),
                        ),
                    ),
                ),
            ),
            onBack = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun PaymentCardPreview() {
    DojoLearnTheme {
        PaymentCard(
            payment = Payment(
                id = 7001,
                amount = 299.00,
                currency = "USD",
                status = "completed",
                description = "Suscripci\u00f3n Pro",
                createdAt = "2026-01-15T10:00:00Z",
                items = listOf(
                    PaymentItem(
                        name = "Desarrollo Android con Kotlin",
                        amount = 299.00,
                        currency = "USD",
                    ),
                ),
            ),
        )
    }
}
