package org.github.tbib.composeui.dropdown.normal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import org.github.tbib.composeui.MyTextFieldWithValueUI

@Composable
internal fun <T> DisplayDropDown(
    maxHeight: Dp,
    modifier: Modifier = Modifier,
    listOfItems: List<T>,
    onDropDownItemSelected: (item: T) -> Unit,
    dropdownItem: @Composable (item: T) -> Unit,
    searchPlaceHolder: @Composable () -> Unit,
    onChange: (value: T) -> Unit,
    searchIn: ((item: T) -> String)? = null,
    disableSelectItem: T?,
    selectedItem: T?,
    textStyle: TextStyle,
    bgSelectedColor: Color,
    focusedIndicatorColor: Color,
    selectedIndicatorColor: Color = focusedIndicatorColor,
    popupBackgroundColor: Color = Color.White,
    focusedContainerColor: Color = Color.White,
    unfocusedContainerColor: Color = Color.White,
    unfocusedIndicatorColor: Color = Color(0xffE5E7EB),
    validValue: Boolean = true,
    errorIndicatorColor: Color = Color(0xffF70A0A),
) {
    var searchedOption by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val items = remember(searchedOption, listOfItems) {
        if (searchIn != null && searchedOption.isNotEmpty()) {
            listOfItems.filter { searchIn(it).contains(searchedOption, ignoreCase = true) }
        } else {
            listOfItems
        }
    }

    Surface(
        modifier = modifier
            .requiredSizeIn(maxHeight = maxHeight)
            .zIndex(Int.MAX_VALUE.toFloat()),
        color = popupBackgroundColor,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (searchIn != null) {
                MyTextFieldWithValueUI(
                    textStyle = textStyle,
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    value = searchedOption,
                    onValueChange = { searchedOption = it },
                    trailingIcon = { Icon(Icons.Outlined.Search, null) },
                    placeholder = searchPlaceHolder,
                    interactionSource = remember { MutableInteractionSource() },
                    focusedContainerColor = focusedContainerColor,
                    unfocusedContainerColor = unfocusedContainerColor,
                    focusedIndicatorColor = focusedIndicatorColor,
                    unfocusedIndicatorColor = unfocusedIndicatorColor,
                    showErrorMessage = false,
                    validValue = validValue,
                    errorIndicatorColor = errorIndicatorColor,
                    maxLength = null
                )
            }

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                itemsIndexed(items) { _, item ->
                    val isSelected =
                        (item == selectedItem || (selectedItem != null && item.toString() == selectedItem.toString()))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(if (isSelected) bgSelectedColor else Color.Transparent)
                            .drawBehind {
                                if (isSelected) {
                                    val strokeWidth = 2.5.dp.toPx()
                                    val indicatorHeight = 44.dp.toPx()
                                    val yOffset = (size.height - indicatorHeight) / 2
                                    drawLine(
                                        color = selectedIndicatorColor,
                                        start = Offset(strokeWidth / 2, yOffset),
                                        end = Offset(strokeWidth / 2, yOffset + indicatorHeight),
                                        strokeWidth = strokeWidth
                                    )
                                }
                            }

                            .clickable {
                                if (item == disableSelectItem) return@clickable
                                onDropDownItemSelected(item)
                                searchedOption = ""
                                onChange(item)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {

                            Box(modifier = Modifier) {
                                dropdownItem(item)
                            }
                        }
                    }
                }
            }
        }
    }
}
