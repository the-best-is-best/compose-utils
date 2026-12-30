package org.github.tbib.composeui.dropdown.multi_selection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.outlined.Clear
import org.github.tbib.composeui.internal.icons.outlined.KeyboardArrowDown
import org.github.tbib.composeui.internal.icons.outlined.KeyboardArrowUp
import org.github.tbib.composeui.internal.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import org.github.tbib.composeui.MyTextFieldWithValueUI
import org.github.tbib.composeui.dropdown.states.MultiDropdownState

@Composable
fun <T> MultiSearchableDropDown(
    modifier: Modifier = Modifier,
    listOfItems: List<T>,
    enable: Boolean = true,
    readOnly: Boolean = true,
    title: @Composable () -> Unit = { Text(text = "title Option") },
    placeholder: @Composable () -> Unit = { Text(text = "Select Options") },
    searchPlaceHolder: @Composable () -> Unit = { Text(text = "Search") },
    leadingIcon: (@Composable () -> Unit)? = null,
    openedIcon: ImageVector = Icons.Outlined.KeyboardArrowUp,
    closedIcon: ImageVector = Icons.Outlined.KeyboardArrowDown,
    openedIconColor: Color = LocalContentColor.current,
    closedIconColor: Color = LocalContentColor.current,
    onSelectionChanged: (Set<T>) -> Unit,
    dropdownItem: @Composable (T, Boolean) -> Unit,
    state: MultiDropdownState<T>,
    selectedOptionTextDisplay: @Composable (Set<T>) -> String,
    showClearButton: Boolean = false,
    textStyle: TextStyle = TextStyle.Default,
    disableSelectItem: Set<T>? = null,
    searchIn: ((item: T) -> String)? = null,
    bgSelectedColor: Color,
    focusedIndicatorColor: Color = Color.Blue,
    selectedIndicatorColor: Color = focusedIndicatorColor,
    unfocusedIndicatorColor: Color = Color(0xffE5E7EB),
    activeBorderWidth: Dp = 2.dp,
    focusedContainerColor: Color = Color.White,
    unfocusedContainerColor: Color = Color.White,
    popupBackgroundColor: Color = Color.White,
    shadowColor: Color? = null,
    shape: Shape = RoundedCornerShape(8.dp),
    error: String? = null,
    validValue: Boolean = true,
    errorIndicatorColor: Color = Color(0xffF70A0A),
    /** Type-ahead mode: the field is the search box (type to filter), [searchIcon] replaces the arrow. Needs [searchIn]. */
    inlineSearch: Boolean = false,
    searchIcon: (@Composable () -> Unit)? = null,
) {
    val density = LocalDensity.current
    var textFieldBounds by remember { mutableStateOf(IntRect.Zero) }
    val maxMenuHeight = 320.dp
    // Text typed in inline-search mode; null while not typing (the field then shows the selection)
    var query by remember { mutableStateOf<String?>(null) }
    // Hoisted out of the field call so conditional composables never shift the remembered interactionSource
    val selectedDisplay = selectedOptionTextDisplay(state.selectedItems)
    val fieldInteractionSource = remember { MutableInteractionSource() }
    LaunchedEffect(fieldInteractionSource) {
        fieldInteractionSource.interactions.collect {
            if (it is PressInteraction.Release && enable) {
                state.expanded = if (inlineSearch) true else !state.expanded
            }
        }
    }
    val typed = query
    val shownItems = if (inlineSearch && searchIn != null && !typed.isNullOrEmpty()) {
        listOfItems.filter { searchIn(it).contains(typed, ignoreCase = true) }
    } else {
        listOfItems
    }
    // The open list; a popup normally, inline under the field in inlineSearch mode
    val list: @Composable (Modifier) -> Unit = { listModifier ->
        MultiDisplayDropDown(
            listOfItems = shownItems,
            modifier = listModifier,
            maxHeight = maxMenuHeight,
            onSelectionChanged = {
                state.selectedItems = it
                onSelectionChanged(it)
            },
            dropdownItem = dropdownItem,
            searchPlaceHolder = searchPlaceHolder,
            searchIn = if (inlineSearch) null else searchIn,
            selectedItems = state.selectedItems,
            disableSelectItem = disableSelectItem,
            textStyle = textStyle,
            bgSelectedColor = bgSelectedColor,
            focusedIndicatorColor = focusedIndicatorColor,
            selectedIndicatorColor = selectedIndicatorColor,
            popupBackgroundColor = popupBackgroundColor,
            focusedContainerColor = focusedContainerColor,
            unfocusedContainerColor = unfocusedContainerColor,
            unfocusedIndicatorColor = unfocusedIndicatorColor,
            errorIndicatorColor = errorIndicatorColor,
        )
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier.onGloballyPositioned { coordinates ->
                val position = coordinates.positionInRoot()
                textFieldBounds = IntRect(
                    position.x.toInt(),
                    position.y.toInt(),
                    position.x.toInt() + coordinates.size.width,
                    position.y.toInt() + coordinates.size.height
                )
            }
        ) {
            title()
            MyTextFieldWithValueUI(
                error = error,
                showErrorMessage = error != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (!(if (inlineSearch) focusState.hasFocus else focusState.isFocused)) {
                            state.expanded = false
                            query = null
                        }
                    },
                value = query ?: selectedDisplay,
                textStyle = textStyle,
                readOnly = if (inlineSearch) false else readOnly,
                // Compose starts no IME session for KeyboardOptions.Default, so inline search asks for a text keyboard
                keyboardOptions = if (inlineSearch) KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done) else KeyboardOptions.Default,
                enabled = enable,
                onValueChange = {
                    if (inlineSearch) {
                        query = it
                        state.expanded = true
                    }
                },
                placeholder = placeholder,
                leadingIcon = { leadingIcon?.invoke() },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (showClearButton && state.selectedItems.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "Clear",
                                modifier = Modifier.clickable {
                                    state.selectedItems = emptySet()
                                    onSelectionChanged(emptySet())
                                }
                            )
                        }
                        if (inlineSearch) {
                            searchIcon?.invoke() ?: Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = closedIconColor
                            )
                        } else {
                            Icon(
                                imageVector = if (state.expanded) openedIcon else closedIcon,
                                contentDescription = "Toggle",
                                modifier = Modifier.clickable {
                                    if (enable) {
                                        state.expanded = !state.expanded
                                    }
                                },
                                tint = if (state.expanded) openedIconColor else closedIconColor
                            )
                        }
                    }
                },
                interactionSource = fieldInteractionSource,
                focusedContainerColor = focusedContainerColor,
                unfocusedContainerColor = unfocusedContainerColor,
                focusedIndicatorColor = focusedIndicatorColor,
                activeBorderWidth = activeBorderWidth,
                unfocusedIndicatorColor = unfocusedIndicatorColor,
                shape = shape,
                shadowColor = shadowColor,
                validValue = validValue,
                errorIndicatorColor = errorIndicatorColor,
                maxLength = null
            )

            // Inline search: the list sits right under the field (no separate window, so the keyboard stays on the field)
            if (inlineSearch && state.expanded && shownItems.isNotEmpty()) {
                list(Modifier.fillMaxWidth().padding(top = 4.dp))
            }
        }

        if (state.expanded && !inlineSearch) {
            val popupWidth = with(density) { textFieldBounds.width.toDp() }

            Popup(
                popupPositionProvider = object : PopupPositionProvider {
                    override fun calculatePosition(
                        anchorBounds: IntRect,
                        windowSize: IntSize,
                        layoutDirection: LayoutDirection,
                        popupContentSize: IntSize
                    ): IntOffset = IntOffset(textFieldBounds.left, textFieldBounds.bottom)
                },
                onDismissRequest = { state.expanded = false },
                properties = PopupProperties(focusable = true)
            ) {
                list(Modifier.width(popupWidth))
            }
        }
    }
}
