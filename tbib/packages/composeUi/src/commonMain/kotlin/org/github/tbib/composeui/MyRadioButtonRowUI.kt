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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun <T> MyRadioButtonRowUI(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    displayItem: @Composable (T) -> Unit,
    modifier: Modifier = Modifier,
    circleSize: Dp = 24.dp,
    selectedColor: Color = Color(0xFF0C91C0),
    unselectedColor: Color = Color(0xFFE0E0E0),
    backgroundColor: Color = Color.Transparent,
    error: String? = null,
    showErrorMessage: Boolean = false,
    errorColor: Color = Color.Red,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    itemModifier: List<Modifier> = listOf(),
) {
    val hasError = !error.isNullOrEmpty() && showErrorMessage
    val currentUnselectedColor = if (hasError) errorColor else unselectedColor

    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, item ->
                val isSelected = (item == selectedOption)
                val modifier = itemModifier.getOrNull(index) ?: Modifier
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            onOptionSelected(item)
                        }
                ) {
                    val boxModifier = if (backgroundColor != Color.Transparent) {
                        Modifier
                            .size(circleSize)
                            .shadow(
                                elevation = 2.dp,
                                shape = CircleShape,
                                clip = false,
                                ambientColor = Color(0x0D000000),
                                spotColor = Color(0x0D000000),
                            )
                            .border(
                                width = if (isSelected) 7.dp else 1.dp,
                                color = if (isSelected) selectedColor else currentUnselectedColor,
                                shape = CircleShape,
                            )
                            .background(backgroundColor, CircleShape)
                    } else {
                        Modifier
                            .size(circleSize)
                            .border(
                                width = if (isSelected) 7.dp else 1.dp,
                                color = if (isSelected) selectedColor else currentUnselectedColor,
                                shape = CircleShape,
                            )
                            .background(Color.Transparent, CircleShape)
                    }

                    Box(
                        modifier = boxModifier,
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected && backgroundColor != Color.Transparent) {
                            Box(
                                modifier = Modifier
                                    .size(circleSize - 14.dp)
                                    .background(backgroundColor, CircleShape),
                            )
                        }
                    }

                    displayItem(item)
                }
            }
        }

        // Animated error wrapper below the Radio button Row hierarchy
        AnimatedVisibility(
            visible = hasError,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            error?.let { errText ->
                Text(
                    text = errText,
                    color = errorColor,
                    style = TextStyle(fontSize = 15.sp),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun MyRadioButtonRowUIPreview() {
    var selectedOption by remember { mutableStateOf("Female") }
    val options = listOf("Male", "Female", "Other")

    Column(
        modifier = Modifier
            .background(Color.White)
            .padding(16.dp),
    ) {
        MyRadioButtonRowUI(
            options = options,
            selectedOption = selectedOption,
            onOptionSelected = { selectedOption = it },
            selectedColor = Color(0xFF155DFC),
            unselectedColor = Color(0xFFE0E0E0),
            circleSize = 22.dp,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            displayItem = { item ->
                Text(
                    text = item,
                    color = Color(0xFF0A1838),
                    fontSize = 15.sp,
                )
            },
        )
    }
}
