package org.github.tbib.composeui.date_timer_pickers.dialogs.date_picker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.automirrored.filled.KeyboardArrowLeft
import org.github.tbib.composeui.internal.icons.automirrored.filled.KeyboardArrowRight
import org.github.tbib.composeui.internal.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.github.tbib.tdatetimeext.extensions.clamp
import org.github.tbib.tdatetimeext.extensions.isLeapYear
import org.github.tbib.tdatetimeext.extensions.now
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDatePicker
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDialog
import org.github.tbib.composeui.date_timer_pickers.dialogs.PickerDoneButton
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

private val MONTH_NAMES = arrayOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private val DAY_OF_WEEK_HEADERS = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

private fun getDaysInMonth(year: Int, monthNumber: Int): Int {
    return when (monthNumber) {
        2 -> if (isLeapYear(year)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

/** Weeks start on Monday: Monday = 0 … Sunday = 6. */
private fun DayOfWeek.toMondayBasedIndex(): Int = when (this) {
    DayOfWeek.MONDAY -> 0
    DayOfWeek.TUESDAY -> 1
    DayOfWeek.WEDNESDAY -> 2
    DayOfWeek.THURSDAY -> 3
    DayOfWeek.FRIDAY -> 4
    DayOfWeek.SATURDAY -> 5
    DayOfWeek.SUNDAY -> 6
}

private data class CalendarDay(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
)

private fun generateCalendarDays(year: Int, monthNumber: Int): List<CalendarDay> {
    val result = mutableListOf<CalendarDay>()

    val firstDayOfMonth = LocalDate(year, monthNumber, 1)
    val firstDayOffset = firstDayOfMonth.dayOfWeek.toMondayBasedIndex()
    val daysInCurrentMonth = getDaysInMonth(year, monthNumber)

    // Trailing days from previous month
    if (firstDayOffset > 0) {
        val prevMonthNumber = if (monthNumber == 1) 12 else monthNumber - 1
        val prevYear = if (monthNumber == 1) year - 1 else year
        val daysInPrevMonth = getDaysInMonth(prevYear, prevMonthNumber)
        val startDay = (daysInPrevMonth - firstDayOffset) + 1
        for (day in startDay..daysInPrevMonth) {
            result.add(CalendarDay(LocalDate(prevYear, prevMonthNumber, day), isCurrentMonth = false))
        }
    }

    // Current month days
    for (day in 1..daysInCurrentMonth) {
        result.add(CalendarDay(LocalDate(year, monthNumber, day), isCurrentMonth = true))
    }

    // Leading days from next month to complete 5 or 6 rows (35 or 42 cells)
    val totalCells = if (result.size > 35) 42 else 35
    val remainingCells = totalCells - result.size
    if (remainingCells > 0) {
        val nextMonthNumber = if (monthNumber == 12) 1 else monthNumber + 1
        val nextYear = if (monthNumber == 12) year + 1 else year
        for (day in 1..remainingCells) {
            result.add(CalendarDay(LocalDate(nextYear, nextMonthNumber, day), isCurrentMonth = false))
        }
    }

    return result
}

private fun navigateMonth(currentYear: Int, currentMonth: Int, delta: Int): Pair<Int, Int> {
    var newMonth = currentMonth + delta
    var newYear = currentYear
    while (newMonth > 12) {
        newMonth -= 12
        newYear += 1
    }
    while (newMonth < 1) {
        newMonth += 12
        newYear -= 1
    }
    return newYear to newMonth
}

private fun isDateSelectable(date: LocalDate, minDate: LocalDate?, maxDate: LocalDate?): Boolean {
    val isAfterMin = minDate == null || date >= minDate
    val isBeforeMax = maxDate == null || date <= maxDate
    return isAfterMin && isBeforeMax
}

@Composable
fun NewDatePickerDialog(
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    initialDate: LocalDate = LocalDate.now(),
    config: ConfigDatePicker = ConfigDatePicker(),
    dialogConfig: ConfigDialog = ConfigDialog(),
    useCustomDoneButton: Boolean = true,
) {
    var selectedDate by remember(initialDate) { mutableStateOf<LocalDate?>(initialDate) }
    var displayedYear by remember(initialDate) { mutableStateOf(initialDate.year) }
    var displayedMonth by remember(initialDate) { mutableStateOf(initialDate.month.number) }
    var isYearPickerOpen by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()

    // Color definitions for Light (#00309E) and Dark (#155DFC) modes matching requirements
    val containerBg = if (isDark) Color(0xFF242426) else Color.White
    val textPrimary = if (isDark) Color.White else Color.Black
    val textDayHeader = Color(0xFF8E8E93)
    val textOutOfMonth = if (isDark) Color(0xFF636366) else Color(0xFFC7C7CC)
    val selectedCircleBg = Color(0xFF155DFC)
    val selectedText = Color.White
    val todayDotColor = Color(0xFFFF3B30)
    val doneButtonBg = Color.Black
    val doneButtonText = Color.White
    val navIconTint = if (isDark) Color(0xFFE5E5EA) else Color(0xFF3C3C43)

    val today = remember { LocalDate.now() }

    val confirmSelection = {
        val baseDate = selectedDate ?: initialDate
        val targetDate = if (baseDate.year != displayedYear || baseDate.month.number != displayedMonth) {
            val maxDays = getDaysInMonth(displayedYear, baseDate.month.number)
            val targetDay = baseDate.day.coerceAtMost(maxDays)
            val newDate = LocalDate(displayedYear, baseDate.month.number, targetDay)
            if (isDateSelectable(newDate, config.minDate, config.maxDate)) {
                newDate
            } else {
                newDate.clamp(config.minDate, config.maxDate)
            }
        } else {
            baseDate
        }
        onDateSelected(targetDate)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = dialogConfig.modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = containerBg,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                // Top Header Row: "April 2026 >" and Month Navigation Arrows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { isYearPickerOpen = !isYearPickerOpen }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "${MONTH_NAMES[(displayedMonth - 1).coerceIn(0, 11)]} $displayedYear",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Toggle Year Selector",
                            tint = textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    if (!isYearPickerOpen) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val (y, m) = navigateMonth(displayedYear, displayedMonth, -1)
                                    displayedYear = y
                                    displayedMonth = m
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous Month",
                                    tint = navIconTint,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = {
                                    val (y, m) = navigateMonth(displayedYear, displayedMonth, 1)
                                    displayedYear = y
                                    displayedMonth = m
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next Month",
                                    tint = navIconTint,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isYearPickerOpen) {
                    // Year Selector Grid
                    val yearList = remember(config.yearRange) { config.yearRange.toList() }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                    ) {
                        items(yearList) { year ->
                            val isSelectedYear = (year == displayedYear)
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelectedYear) selectedCircleBg else Color.Transparent)
                                    .clickable {
                                        val current = selectedDate ?: initialDate
                                        val maxDays = getDaysInMonth(year, current.month.number)
                                        val targetDay = current.day.coerceAtMost(maxDays)
                                        val newDate = LocalDate(year, current.month.number, targetDay)
                                        val clampedDate =
                                            if (isDateSelectable(newDate, config.minDate, config.maxDate)) {
                                                newDate
                                            } else {
                                                newDate.clamp(config.minDate, config.maxDate)
                                            }
                                        selectedDate = clampedDate
                                        displayedYear = year
                                        displayedMonth = current.month.number
                                        isYearPickerOpen = false
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = year.toString(),
                                    fontSize = 16.sp,
                                    fontWeight = if (isSelectedYear) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelectedYear) Color.White else textPrimary,
                                )
                            }
                        }
                    }
                } else {
                    // Day of Week Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        DAY_OF_WEEK_HEADERS.forEach { header ->
                            Text(
                                text = header,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textDayHeader,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val calendarDays = remember(displayedYear, displayedMonth) {
                        generateCalendarDays(displayedYear, displayedMonth)
                    }

                    // Calendar Days Grid
                    val rows = calendarDays.chunked(7)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround,
                            ) {
                                week.forEach { (date, isCurrentMonth) ->
                                    val isSelected = (selectedDate == date)
                                    val isToday = (date == today)
                                    val isSelectable = isDateSelectable(date, config.minDate, config.maxDate)

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) selectedCircleBg else Color.Transparent,
                                                )
                                                .clickable(enabled = isSelectable) {
                                                    selectedDate = date
                                                    displayedYear = date.year
                                                    displayedMonth = date.month.number
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                            ) {
                                                Text(
                                                    text = date.day.toString(),
                                                    fontSize = 15.sp,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = when {
                                                        isSelected -> selectedText
                                                        !isCurrentMonth -> textOutOfMonth
                                                        !isSelectable -> textOutOfMonth.copy(alpha = 0.5f)
                                                        else -> textPrimary
                                                    },
                                                )
                                                if (config.showTodayIndicator && isToday && !isSelected) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .background(todayDotColor, CircleShape),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Area
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!useCustomDoneButton && dialogConfig.confirmButton != null) {
                        dialogConfig.confirmButton.invoke {
                            confirmSelection()
                        }
                    } else {
                        PickerDoneButton(
                            text = config.doneButtonText,
                            onClick = { confirmSelection() },
                            backgroundColor = doneButtonBg,
                            textColor = doneButtonText,
                        )
                    }
                }
            }
        }
    }
}
