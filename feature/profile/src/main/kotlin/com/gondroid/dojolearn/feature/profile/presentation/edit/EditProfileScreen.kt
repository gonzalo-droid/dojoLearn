package com.gondroid.dojolearn.feature.profile.presentation.edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.components.DojoLearnTextField
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import java.io.File

@Composable
fun EditProfileRoute(
    onBack: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBack()
    }
    EditProfileScreen(
        uiState = uiState,
        onBack = onBack,
        onFirstNameChange = viewModel::onFirstNameChange,
        onLastNameChange = viewModel::onLastNameChange,
        onSecondLastNameChange = viewModel::onSecondLastNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onPhoneCodeChange = viewModel::onPhoneCodeChange,
        onDocumentTypeChange = viewModel::onDocumentTypeChange,
        onDocumentNumberChange = viewModel::onDocumentNumberChange,
        onGenderChange = viewModel::onGenderChange,
        onDateOfBirthChange = viewModel::onDateOfBirthChange,
        onAddressChange = viewModel::onAddressChange,
        onCountryChange = viewModel::onCountryChange,
        onAvatarSelected = viewModel::onAvatarSelected,
        onSave = viewModel::save,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    uiState: EditProfileUiState,
    onBack: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onSecondLastNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPhoneCodeChange: (String) -> Unit,
    onDocumentTypeChange: (String) -> Unit,
    onDocumentNumberChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onDateOfBirthChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onCountryChange: (String) -> Unit,
    onAvatarSelected: (Uri?) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    var showAvatarDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) onAvatarSelected(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) onAvatarSelected(cameraImageUri)
    }

    if (showAvatarDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarDialog = false },
            title = {
                Text(
                    text = "Seleccionar foto",
                    style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                )
            },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showAvatarDialog = false
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Galería",
                            style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextPrimary),
                        )
                    }
                    TextButton(
                        onClick = {
                            showAvatarDialog = false
                            val file = File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file,
                            )
                            cameraImageUri = uri
                            cameraLauncher.launch(uri)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "C\u00e1mara",
                            style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextPrimary),
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAvatarDialog = false }) {
                    Text(
                        text = "Cancelar",
                        style = DojoLearnTypography.labelLarge.copy(color = DojoLearnColors.TextSecondary),
                    )
                }
            },
            containerColor = DojoLearnColors.BackgroundCard,
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Editar perfil",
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
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = DojoLearnDimens.SpacingXxl),
                    contentAlignment = Alignment.Center,
                ) {
                    Box {
                        AsyncImage(
                            model = uiState.selectedAvatarUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(DojoLearnColors.AccentSoft),
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(DojoLearnColors.Accent)
                                .align(Alignment.BottomEnd)
                                .clickable { showAvatarDialog = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Cambiar foto",
                                tint = DojoLearnColors.TextPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding),
                ) {
                    DojoLearnTextField(
                        value = uiState.firstName,
                        onValueChange = onFirstNameChange,
                        label = "Nombre",
                        isError = uiState.firstNameError != null,
                        errorMessage = uiState.firstNameError,
                        leadingIcon = Icons.Rounded.Person,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.lastName,
                        onValueChange = onLastNameChange,
                        label = "Apellido paterno",
                        isError = uiState.lastNameError != null,
                        errorMessage = uiState.lastNameError,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.secondLastName,
                        onValueChange = onSecondLastNameChange,
                        label = "Apellido materno",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.phone,
                        onValueChange = onPhoneChange,
                        label = "Tel\u00e9fono",
                        keyboardType = KeyboardType.Phone,
                        isError = uiState.phoneError != null,
                        errorMessage = uiState.phoneError,
                        leadingIcon = Icons.Rounded.Phone,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.phoneCode,
                        onValueChange = onPhoneCodeChange,
                        label = "C\u00f3digo telef\u00f3nico",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.documentType,
                        onValueChange = onDocumentTypeChange,
                        label = "Tipo documento",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.documentNumber,
                        onValueChange = onDocumentNumberChange,
                        label = "N\u00famero documento",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.gender,
                        onValueChange = onGenderChange,
                        label = "G\u00e9nero",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.dateOfBirth,
                        onValueChange = onDateOfBirthChange,
                        label = "Fecha de nacimiento",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.address,
                        onValueChange = onAddressChange,
                        label = "Direcci\u00f3n",
                        leadingIcon = Icons.Rounded.Home,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    DojoLearnTextField(
                        value = uiState.country,
                        onValueChange = onCountryChange,
                        label = "Pa\u00eds",
                        leadingIcon = Icons.Rounded.Place,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

                    if (uiState.error != null) {
                        DojoLearnErrorBanner(message = uiState.error)
                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    }

                    if (uiState.isLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = DojoLearnColors.Accent)
                        }
                    } else {
                        DojoLearnGradientButton(
                            text = "Guardar cambios",
                            gradient = DojoLearnColors.AccentGradient,
                            onClick = onSave,
                            enabled = !uiState.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun EditProfileScreenPreview() {
    DojoLearnTheme {
        EditProfileScreen(
            uiState = EditProfileUiState(
                firstName = "Carlos",
                lastName = "Mendoza",
                secondLastName = "Rivera",
                phone = "987654321",
                phoneCode = "+51",
                documentType = "DNI",
                documentNumber = "12345678",
                gender = "Masculino",
                dateOfBirth = "1990-05-15",
                address = "Av. Los \u00c1lamos 123",
                country = "Per\u00fa",
            ),
            onBack = {},
            onFirstNameChange = {},
            onLastNameChange = {},
            onSecondLastNameChange = {},
            onPhoneChange = {},
            onPhoneCodeChange = {},
            onDocumentTypeChange = {},
            onDocumentNumberChange = {},
            onGenderChange = {},
            onDateOfBirthChange = {},
            onAddressChange = {},
            onCountryChange = {},
            onAvatarSelected = {},
            onSave = {},
        )
    }
}
