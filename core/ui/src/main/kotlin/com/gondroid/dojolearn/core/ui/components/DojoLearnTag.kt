package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnTag(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = DojoLearnColors.AccentSoft,
    textColor: Color = DojoLearnColors.AccentLight
) {
    Text(
        text = text,
        style = DojoLearnTypography.labelSmall.copy(
            color = textColor,
            fontWeight = FontWeight.Medium
        ),
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnTagPreview() {
    DojoLearnTheme {
        DojoLearnTag(
            text = "Nuevo",
            modifier = Modifier.padding(16.dp)
        )
    }
}
