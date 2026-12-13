package org.github.tbib.composeui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MyOtpInputFieldUI(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    otpLength: Int = 6,
    onOtpComplete: ((String) -> Unit)? = null,
    textStyle: TextStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium),
    containerColor: Color = Color.White,
    focusedBorderColor: Color = Color(0xFF0C91C0),
    unfocusedBorderColor: Color = Color.Transparent,
    errorBorderColor: Color = Color.Red,
    activeBorderWidth: Dp = 2.dp,
    error: String? = null,
    showErrorMessage: Boolean = false,
    enabled: Boolean = true,
    autoFocus: Boolean = true,
    isMasked: Boolean = false,
    maskChar: String = "•",
    shape: Shape = RoundedCornerShape(12.dp),
    shadowColor: Color? = null,
    spacing: Dp = 8.dp,
    keyboardType: KeyboardType = KeyboardType.Number,
) {
    val focusRequester = remember { FocusRequester() }

    if (autoFocus) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    val hasError = !error.isNullOrEmpty() && showErrorMessage

    Column(modifier = modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
            BasicTextField(
                value = value,
                onValueChange = { input ->
                    if (!enabled) return@BasicTextField
                    val cleaned = if (keyboardType == KeyboardType.Number) {
                        input.filter { it.isDigit() }.take(otpLength)
                    } else {
                        input.take(otpLength)
                    }
                    onValueChange(cleaned)
                    if (cleaned.length == otpLength) {
                        onOtpComplete?.invoke(cleaned)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                enabled = enabled,
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .fillMaxWidth()
                    .alpha(0f),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        if (enabled) {
                            focusRequester.requestFocus()
                        }
                    },
            ) {
                repeat(otpLength) { index ->
                    val char = value.getOrNull(index)?.toString().orEmpty()
                    val displayChar = if (isMasked && char.isNotEmpty()) maskChar else char
                    val isFocused = index == value.length && enabled

                    val currentBorderColor = when {
                        hasError -> errorBorderColor
                        isFocused -> focusedBorderColor
                        else -> unfocusedBorderColor
                    }

                    val borderWidth = if (isFocused || hasError) activeBorderWidth else 1.dp

                    val itemModifier = if (shadowColor != null) {
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .dropShadow(
                                shape = shape,
                                shadow = Shadow(
                                    radius = 4.dp,
                                    spread = 0.dp,
                                    offset = DpOffset(0.dp, 4.dp),
                                    color = shadowColor,
                                    alpha = 0.25f,
                                    blendMode = BlendMode.SrcOver
                                )
                            )
                    } else {
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    }

                    Box(
                        modifier = itemModifier
                            .background(containerColor, shape)
                            .border(
                                width = borderWidth,
                                color = currentBorderColor,
                                shape = shape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = displayChar,
                            style = textStyle,
                        )
                    }
                }
            }
        }

        // Animated error message display
        AnimatedVisibility(
            visible = hasError,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            error?.let { errText ->
                Text(
                    text = errText,
                    color = errorBorderColor,
                    style = TextStyle(fontSize = 12.sp),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
                )
            }
        }
    }
}
