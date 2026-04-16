package com.gondroid.dojolearn.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    leadingIcon: ImageVector? = null,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            isError = isError,
            shape = DojoLearnShapes.medium,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            leadingIcon = if (leadingIcon != null) {
                { Icon(imageVector = leadingIcon, contentDescription = null, tint = DojoLearnColors.TextMuted) }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                            tint = DojoLearnColors.TextMuted
                        )
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DojoLearnColors.BackgroundCard,
                unfocusedContainerColor = DojoLearnColors.BackgroundCard,
                focusedBorderColor = DojoLearnColors.AccentLight,
                unfocusedBorderColor = DojoLearnColors.Border,
                errorBorderColor = DojoLearnColors.Warm,
                errorLabelColor = DojoLearnColors.Warm,
                focusedLabelColor = DojoLearnColors.AccentLight,
                unfocusedLabelColor = DojoLearnColors.TextMuted,
                cursorColor = DojoLearnColors.AccentLight,
                focusedTextColor = DojoLearnColors.TextPrimary,
                unfocusedTextColor = DojoLearnColors.TextPrimary,
            )
        )
        AnimatedVisibility(visible = isError && errorMessage != null) {
            Text(
                text = errorMessage.orEmpty(),
                style = DojoLearnTypography.bodySmall.copy(color = DojoLearnColors.Warm),
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnTextFieldPreview() {
    DojoLearnTheme {
        DojoLearnTextField(
            value = "",
            onValueChange = {},
            label = "Correo electrónico",
            placeholder = "tu@email.com",
            isError = true,
            errorMessage = "Correo no válido",
            modifier = Modifier.padding(16.dp)
        )
    }
}
