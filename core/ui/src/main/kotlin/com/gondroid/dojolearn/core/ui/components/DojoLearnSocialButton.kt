package com.gondroid.dojolearn.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.R
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnSocialButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = DojoLearnShapes.medium,
        border = BorderStroke(1.dp, DojoLearnColors.BorderLight),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = DojoLearnColors.TextSecondary
        )
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = DojoLearnTypography.labelMedium.copy(color = DojoLearnColors.TextSecondary)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnSocialButtonPreview() {
    DojoLearnTheme {
        DojoLearnSocialButton(
            text = "Continuar con Google",
            icon = R.drawable.ic_google,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
