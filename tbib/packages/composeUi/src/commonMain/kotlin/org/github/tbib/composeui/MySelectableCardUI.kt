package org.github.tbib.composeui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.filled.Check
import org.github.tbib.composeui.internal.icons.filled.Language
import org.github.tbib.composeui.internal.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Generic selectable card / button UI component.
 * Fully customizable (text, icon slot or painter, colors, dimensions, shape, typography, custom content)
 * suitable for any project requiring toggleable or selectable option cards (roles, filters, options, tags, etc.).
 */
@Composable
fun MySelectableCardUI(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    height: Dp = 52.dp,
    shape: Shape = RoundedCornerShape(8.dp),
    selectedBackgroundColor: Color = Color(0xFF155DFC),
    unselectedBackgroundColor: Color = Color.White,
    selectedBorderColor: Color = selectedBackgroundColor,
    unselectedBorderColor: Color = Color(0xFFF1F1F1),
    selectedContentColor: Color = Color.White,
    unselectedContentColor: Color = Color(0xFF0A1838),
    borderWidth: Dp = 1.dp,
    contentPadding: Dp = 12.dp,
    iconSpacing: Dp = 8.dp,
    textStyle: TextStyle = TextStyle(
        fontSize = 15.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
    ),
    enabled: Boolean = true,
) {
    val borderColor = if (selected) selectedBorderColor else unselectedBorderColor
    val bgColor = if (selected) selectedBackgroundColor else unselectedBackgroundColor
    val textColor = if (selected) selectedContentColor else unselectedContentColor

    Box(
        modifier = modifier
            .height(height)
            .background(bgColor, shape)
            .border(borderWidth, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(horizontal = contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(iconSpacing, Alignment.CenterHorizontally),
        ) {
            icon?.invoke()
            Text(
                text = label,
                style = textStyle.copy(color = textColor),
            )
        }
    }
}

/**
 * Overload of [MySelectableCardUI] accepting an [iconPainter].
 */
@Composable
fun MySelectableCardUI(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconPainter: Painter? = null,
    height: Dp = 52.dp,
    shape: Shape = RoundedCornerShape(8.dp),
    selectedBackgroundColor: Color = Color(0xFF155DFC),
    unselectedBackgroundColor: Color = Color.White,
    selectedBorderColor: Color = selectedBackgroundColor,
    unselectedBorderColor: Color = Color(0xFFF1F1F1),
    selectedContentColor: Color = Color.White,
    unselectedContentColor: Color = Color(0xFF0A1838),
    selectedIconTint: Color = selectedContentColor,
    unselectedIconTint: Color = Color.Unspecified,
    borderWidth: Dp = 1.dp,
    contentPadding: Dp = 12.dp,
    iconSize: Dp = 20.dp,
    iconSpacing: Dp = 8.dp,
    textStyle: TextStyle = TextStyle(
        fontSize = 15.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
    ),
    enabled: Boolean = true,
) {
    val iconTint = if (selected) selectedIconTint else unselectedIconTint

    MySelectableCardUI(
        label = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        icon = if (iconPainter != null) {
            {
                Icon(
                    painter = iconPainter,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize),
                )
            }
        } else null,
        height = height,
        shape = shape,
        selectedBackgroundColor = selectedBackgroundColor,
        unselectedBackgroundColor = unselectedBackgroundColor,
        selectedBorderColor = selectedBorderColor,
        unselectedBorderColor = unselectedBorderColor,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor,
        borderWidth = borderWidth,
        contentPadding = contentPadding,
        iconSpacing = iconSpacing,
        textStyle = textStyle,
        enabled = enabled,
    )
}

/**
 * Custom content overload for [MySelectableCardUI] allowing arbitrary custom layout inside the card.
 */
@Composable
fun MySelectableCardUI(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 52.dp,
    shape: Shape = RoundedCornerShape(8.dp),
    selectedBackgroundColor: Color = Color(0xFF155DFC),
    unselectedBackgroundColor: Color = Color.White,
    selectedBorderColor: Color = selectedBackgroundColor,
    unselectedBorderColor: Color = Color(0xFFF1F1F1),
    borderWidth: Dp = 1.dp,
    contentPadding: Dp = 12.dp,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val borderColor = if (selected) selectedBorderColor else unselectedBorderColor
    val bgColor = if (selected) selectedBackgroundColor else unselectedBackgroundColor

    Box(
        modifier = modifier
            .height(height)
            .background(bgColor, shape)
            .border(borderWidth, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(horizontal = contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            content = content,
        )
    }
}

/**
 * Convenience alias for [MySelectableCardUI].
 */
@Composable
fun MySelectableButtonUI(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconPainter: Painter? = null,
    height: Dp = 52.dp,
    shape: Shape = RoundedCornerShape(8.dp),
    selectedBackgroundColor: Color = Color(0xFF155DFC),
    unselectedBackgroundColor: Color = Color.White,
    selectedBorderColor: Color = selectedBackgroundColor,
    unselectedBorderColor: Color = Color(0xFFF1F1F1),
    selectedContentColor: Color = Color.White,
    unselectedContentColor: Color = Color(0xFF0A1838),
    selectedIconTint: Color = selectedContentColor,
    unselectedIconTint: Color = Color.Unspecified,
    borderWidth: Dp = 1.dp,
    contentPadding: Dp = 12.dp,
    iconSize: Dp = 20.dp,
    iconSpacing: Dp = 8.dp,
    textStyle: TextStyle = TextStyle(
        fontSize = 15.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
    ),
    enabled: Boolean = true,
) {
    MySelectableCardUI(
        label = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        iconPainter = iconPainter,
        height = height,
        shape = shape,
        selectedBackgroundColor = selectedBackgroundColor,
        unselectedBackgroundColor = unselectedBackgroundColor,
        selectedBorderColor = selectedBorderColor,
        unselectedBorderColor = unselectedBorderColor,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor,
        selectedIconTint = selectedIconTint,
        unselectedIconTint = unselectedIconTint,
        borderWidth = borderWidth,
        contentPadding = contentPadding,
        iconSize = iconSize,
        iconSpacing = iconSpacing,
        textStyle = textStyle,
        enabled = enabled,
    )
}

@Preview
@Composable
private fun MySelectableCardUIPreviews() {
    val interpreterIcon = rememberVectorPainter(image = Icons.Default.Language)
    val translatorIcon = rememberVectorPainter(image = Icons.Default.Translate)

    Column(
        modifier = Modifier
            .background(Color(0xFFF9FAFB))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Selectable Option Cards Preview",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0A1838),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MySelectableCardUI(
                label = "Interpreter",
                selected = true,
                onClick = {},
                iconPainter = interpreterIcon,
                modifier = Modifier.weight(1f),
            )

            MySelectableCardUI(
                label = "Translator",
                selected = false,
                onClick = {},
                iconPainter = translatorIcon,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MySelectableCardUI(
                label = "Option Selected",
                selected = true,
                onClick = {},
                icon = {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.weight(1f),
            )

            MySelectableCardUI(
                label = "Option Normal",
                selected = false,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
        }
    }
}
