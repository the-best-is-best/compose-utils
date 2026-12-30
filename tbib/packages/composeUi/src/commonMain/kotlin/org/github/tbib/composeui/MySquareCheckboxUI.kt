package org.github.tbib.composeui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MySquareCheckboxUI(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    cornerRadius: Dp = 5.dp,
    isDark: Boolean = false,
    checkedColor: Color = Color(0xFF00C853),
    uncheckedBackgroundColor: Color = if (isDark) Color(0xFF383838) else Color(0xFFF2F4F7),
    uncheckedBorderColor: Color = if (isDark) Color(0xFF484848) else Color(0xFFE4E7EC),
    checkmarkColor: Color = Color.White,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(if (checked) checkedColor else uncheckedBackgroundColor)
            .border(
                width = if (checked) 0.dp else 1.dp,
                color = if (checked) Color.Transparent else uncheckedBorderColor,
                shape = shape,
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = checkmarkColor,
                modifier = Modifier.size(size * 0.68f),
            )
        }
    }
}
