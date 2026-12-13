package org.github.tbib.composeui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MyOutlineButtonUI(
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    content: @Composable RowScope.() -> Unit,
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(),
    shape: Dp = 8.dp,
    onClick: () -> Unit,
) {
    OutlinedButton(
        modifier = modifier,
        colors = colors,
        shape = RoundedCornerShape(shape),
        contentPadding = PaddingValues(),
        border = border,
        onClick = onClick
    ) {
        content()
    }
}
