package org.github.tbib.composeui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.github.tbib.composeui.extensions.sanitized

@Composable
fun MyTextFieldUI(
    textStyle: TextStyle,
    initValue: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit = {},
    placeholder: @Composable () -> Unit = {},
    readOnly: Boolean = false,
    enabled: Boolean = true,
    onValueChange: (String) -> Unit = {},
    showErrorMessage: Boolean = false,
    error: String? = null,
    leadingIcon: @Composable () -> Unit = {},
    trailingIcon: @Composable () -> Unit = {},
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    focusedContainerColor: Color = Color.White,
    unfocusedContainerColor: Color = Color.White,
    focusedIndicatorColor: Color = Color(0xFF0C91C0),
    unfocusedIndicatorColor: Color = Color(0xffE5E7EB),
    errorIndicatorColor: Color = Color.Red,
    activeBorderWidth: Dp = 2.dp,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    removeSpacing: Boolean = false,
    validValue: Boolean = false,
    maxLength: Int? = null,
    shape: Shape = RoundedCornerShape(8.dp),
    shadowColor: Color? = null,
) {
    var value by remember(initValue) { mutableStateOf(initValue) }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val containerColor = if (isFocused) focusedContainerColor else unfocusedContainerColor
    val hasError = !error.isNullOrEmpty() && showErrorMessage
    val borderColor = when {
        hasError -> errorIndicatorColor
        isFocused -> focusedIndicatorColor
        else -> unfocusedIndicatorColor
    }
    val borderWidth = if (isFocused || hasError) activeBorderWidth else 1.dp

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        title()

        val boxModifier = if (shadowColor != null) {
            Modifier
                .fillMaxWidth()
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
            Modifier.fillMaxWidth()
        }

        Box(modifier = boxModifier) {
            BasicTextField(
                keyboardOptions = keyboardOptions,
                value = value,
                minLines = minLines,
                maxLines = maxLines,
                onValueChange = { input ->
                    val sanitized = if (validValue) input.sanitized(
                        removeSpacing,
                        keyboardOptions.keyboardType
                    ) else input

                    val limitedText = if (maxLength != null) {
                        sanitized.take(maxLength)
                    } else {
                        sanitized
                    }

                    value = limitedText
                    onValueChange(limitedText)
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = textStyle,
                readOnly = readOnly,
                enabled = enabled,
                singleLine = singleLine,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
                decorationBox = { innerTextField ->
                    val rowModifier = if (singleLine) {
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    }

                    Row(
                        modifier = rowModifier
                            .background(
                                color = containerColor,
                                shape = shape
                            )
                            .border(
                                width = borderWidth,
                                color = borderColor,
                                shape = shape
                            )
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.padding(end = 8.dp)) {
                            leadingIcon()
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            if (value.isEmpty()) {
                                placeholder()
                            }
                            innerTextField()
                        }

                        Box(modifier = Modifier.padding(start = 8.dp)) {
                            trailingIcon()
                        }
                    }
                }
            )
        }

        // Animated error display
        AnimatedVisibility(
            visible = hasError,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            error?.let { errText ->
                Text(
                    text = errText,
                    color = errorIndicatorColor,
                    style = TextStyle(fontSize = 12.sp),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
                )
            }
        }
    }
}
