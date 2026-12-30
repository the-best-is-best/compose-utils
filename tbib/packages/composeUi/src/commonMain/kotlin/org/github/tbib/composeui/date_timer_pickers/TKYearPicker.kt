package org.github.tbib.composeui.date_timer_pickers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.automirrored.filled.KeyboardArrowLeft
import org.github.tbib.composeui.internal.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.github.tbib.composeui.date_timer_pickers.config.TextFieldType
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * 1. Core 3x4 Grid Year Picker Component
 */
@Composable
fun TKYearPickerUI(
    selectedYear: Int?,
    onYearSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minYear: Int = Int.MIN_VALUE,
    maxYear: Int = Int.MAX_VALUE,
    title: String = "Select Year",
    containerColor: Color = Color.White,
    selectedYearBgColor: Color = Color(0xFF155DFC),
    selectedYearTextColor: Color = Color.White,
    unselectedYearBgColor: Color = Color(0xFFF6F8FE),
    unselectedYearTextColor: Color = Color(0xFF1F2937),
    titleColor: Color = Color(0xFF1F2937),
    arrowTint: Color = Color(0xFF6B7280),
    disabledArrowTint: Color = Color(0xFFD1D5DB),
    titleStyle: TextStyle = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
    ),
    yearStyle: TextStyle = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
    ),
    shape: Shape = RoundedCornerShape(12.dp),
    yearShape: Shape = RoundedCornerShape(8.dp),
    shadowElevation: Dp = 2.dp,
) {
    val currentYear: Int = remember {
        kotlin.time.Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault()).year
    }
    val effectiveMin = remember(minYear, currentYear) {
        if (minYear == Int.MIN_VALUE) currentYear - 100 else minYear.coerceIn(1, 9999)
    }
    val effectiveMax = remember(maxYear, currentYear, effectiveMin) {
        if (maxYear == Int.MAX_VALUE) currentYear else maxYear.coerceIn(effectiveMin, 9999)
    }
    val totalYears = (effectiveMax - effectiveMin + 1).coerceAtLeast(1)
    val totalPages = ((totalYears + 11) / 12).coerceAtLeast(1)

    val initialPage = remember(selectedYear, effectiveMin, effectiveMax) {
        if (selectedYear != null && selectedYear in effectiveMin..effectiveMax) {
            ((selectedYear - effectiveMin) / 12).coerceIn(0, totalPages - 1)
        } else {
            totalPages - 1
        }
    }

    var currentPage by remember(initialPage) { mutableIntStateOf(initialPage) }

    val pageStartYear = effectiveMin + currentPage * 12
    val pageYears = remember(pageStartYear, effectiveMin, effectiveMax) {
        (pageStartYear until (pageStartYear + 12)).filter { it in effectiveMin..effectiveMax }
    }

    Surface(
        shape = shape,
        color = containerColor,
        shadowElevation = shadowElevation,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header Row: Title & Navigation Arrows (< and >)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = titleStyle.copy(color = titleColor),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val canGoBack = currentPage > 0
                    val canGoForward = currentPage < totalPages - 1

                    IconButton(
                        onClick = { if (canGoBack) currentPage-- },
                        enabled = canGoBack,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Years",
                            tint = if (canGoBack) arrowTint else disabledArrowTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    IconButton(
                        onClick = { if (canGoForward) currentPage++ },
                        enabled = canGoForward,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Years",
                            tint = if (canGoForward) arrowTint else disabledArrowTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // 3x4 Grid of Years
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(pageYears) { year ->
                    val isSelected = year == selectedYear

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(yearShape)
                            .background(if (isSelected) selectedYearBgColor else unselectedYearBgColor)
                            .clickable { onYearSelected(year) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = year.toString(),
                            style = yearStyle.copy(
                                color = if (isSelected) selectedYearTextColor else unselectedYearTextColor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2. Dialog wrapper around [TKYearPickerUI]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TKYearPickerDialog(
    selectedYear: Int?,
    onYearSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    minYear: Int = Int.MIN_VALUE,
    maxYear: Int = Int.MAX_VALUE,
    title: String = "Select Year",
    containerColor: Color = Color.White,
    selectedYearBgColor: Color = Color(0xFF155DFC),
    selectedYearTextColor: Color = Color.White,
    unselectedYearBgColor: Color = Color(0xFFF6F8FE),
    unselectedYearTextColor: Color = Color(0xFF1F2937),
    titleColor: Color = Color(0xFF1F2937),
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        TKYearPickerUI(
            selectedYear = selectedYear,
            onYearSelected = { year ->
                onYearSelected(year)
                onDismissRequest()
            },
            minYear = minYear,
            maxYear = maxYear,
            title = title,
            containerColor = containerColor,
            selectedYearBgColor = selectedYearBgColor,
            selectedYearTextColor = selectedYearTextColor,
            unselectedYearBgColor = unselectedYearBgColor,
            unselectedYearTextColor = unselectedYearTextColor,
            titleColor = titleColor,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * 3. Input field component that intercepts taps and opens [TKYearPickerDialog]
 */
@Composable
fun TKYearPicker(
    selectedYear: Int?,
    onYearSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select year",
    minYear: Int = Int.MIN_VALUE,
    maxYear: Int = Int.MAX_VALUE,
    title: String = "Select Year",
    containerColor: Color = Color.White,
    selectedYearBgColor: Color = Color(0xFF155DFC),
    selectedYearTextColor: Color = Color.White,
    unselectedYearBgColor: Color = Color(0xFFF6F8FE),
    unselectedYearTextColor: Color = Color(0xFF1F2937),
    titleColor: Color = Color(0xFF1F2937),
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    textFieldType: TextFieldType = TextFieldType.Outlined,
    enabled: Boolean = true,
) {
    var showYearDialog by remember { mutableStateOf(false) }

    val clickModifier = modifier.pointerInput(enabled) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            awaitFirstDown(pass = PointerEventPass.Initial)
            val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
            if (upEvent != null) {
                showYearDialog = true
            }
        }
    }

    when (textFieldType) {
        is TextFieldType.Custom -> textFieldType.textField(clickModifier)
        TextFieldType.Outlined -> OutlinedTextField(
            value = selectedYear?.toString() ?: "",
            onValueChange = {},
            modifier = clickModifier.fillMaxWidth(),
            readOnly = true,
            enabled = enabled,
            shape = shape,
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )

        else -> OutlinedTextField(
            value = selectedYear?.toString() ?: "",
            onValueChange = {},
            modifier = clickModifier.fillMaxWidth(),
            readOnly = true,
            enabled = enabled,
            shape = shape,
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }

    if (showYearDialog) {
        TKYearPickerDialog(
            selectedYear = selectedYear,
            onYearSelected = onYearSelected,
            onDismissRequest = { showYearDialog = false },
            minYear = minYear,
            maxYear = maxYear,
            title = title,
            containerColor = containerColor,
            selectedYearBgColor = selectedYearBgColor,
            selectedYearTextColor = selectedYearTextColor,
            unselectedYearBgColor = unselectedYearBgColor,
            unselectedYearTextColor = unselectedYearTextColor,
            titleColor = titleColor,
        )
    }
}
