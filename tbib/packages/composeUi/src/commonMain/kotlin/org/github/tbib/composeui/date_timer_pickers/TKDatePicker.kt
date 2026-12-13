package org.github.tbib.composeui.date_timer_pickers

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import org.github.tbib.tdatetimeext.extensions.clamp
import org.github.tbib.tdatetimeext.extensions.formatLocalDate
import org.github.tbib.tdatetimeext.extensions.now
import org.github.tbib.tdatetimeext.extensions.toEpochMillisAtUtc
import org.github.tbib.tdatetimeext.extensions.withYear
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDatePicker
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDialog
import org.github.tbib.composeui.date_timer_pickers.config.DatePickerStyle
import org.github.tbib.composeui.date_timer_pickers.config.TextFieldType
import org.github.tbib.composeui.date_timer_pickers.config.toSelectableDates
import org.github.tbib.composeui.date_timer_pickers.dialogs.date_picker.DatePickerDialog
import org.github.tbib.composeui.date_timer_pickers.dialogs.date_picker.NewDatePickerDialog
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun TKDatePicker(
    modifier: Modifier = Modifier,
    config: ConfigDatePicker = ConfigDatePicker(),
    dialogConfig: ConfigDialog = ConfigDialog(
        confirmButton = { onClick ->
            ElevatedButton(
                onClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save")
            }
        }
    ),
    colors: DatePickerColors = DatePickerDefaults.colors(),
    onDateSelected: (LocalDate?) -> Unit,
    inputFieldColors: TextFieldColors? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    isDialogOpen: (Boolean) -> Unit,
    textFieldType: TextFieldType = TextFieldType.Outlined,
    onDismiss: () -> Unit = {},
    enable: Boolean = true,
    datePickerStyle: DatePickerStyle = config.datePickerStyle,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val materialDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = config.initDate?.toEpochMillisAtUtc(),
        yearRange = config.yearRange,
        selectableDates = toSelectableDates(
            minDate = config.minDate,
            maxDate = config.maxDate
        )
    )

    var tempDate by remember(config.initDate) { mutableStateOf(config.initDate) }
    val formattedDate by remember { derivedStateOf { tempDate?.formatLocalDate() ?: "" } }

    LaunchedEffect(materialDatePickerState.displayedMonthMillis) {
        val displayedDate =
            Instant.fromEpochMilliseconds(materialDatePickerState.displayedMonthMillis)
                .toLocalDateTime(TimeZone.currentSystemDefault()).date

        val currentSelectedDate = materialDatePickerState.selectedDateMillis?.let {
            Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.currentSystemDefault()).date
        } ?: config.initDate ?: LocalDate.now()

        if (currentSelectedDate.year != displayedDate.year) {
            val newDate = currentSelectedDate.withYear(displayedDate.year)
                .clamp(config.minDate, config.maxDate)
            materialDatePickerState.selectedDateMillis = newDate.toEpochMillisAtUtc()
            tempDate = newDate
        }
    }

    LaunchedEffect(showDatePicker) {
        if (showDatePicker && config.initDate != null) {
            tempDate = config.initDate
        }
        isDialogOpen(showDatePicker)
    }

    val resolvedColors = when (textFieldType) {
        TextFieldType.Outlined -> inputFieldColors ?: OutlinedTextFieldDefaults.colors()
        TextFieldType.Filled -> inputFieldColors ?: TextFieldDefaults.colors()
        else -> null
    }

    val inputModifier = modifier.width(IntrinsicSize.Max).pointerInput(formattedDate) {
        awaitEachGesture {
            awaitFirstDown(pass = PointerEventPass.Initial)
            val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
            if (upEvent != null) {
                showDatePicker = true
            }
        }
    }

    when (textFieldType) {
        is TextFieldType.Custom -> textFieldType.textField(inputModifier)
        TextFieldType.Outlined -> OutlinedTextField(
            modifier = inputModifier,
            shape = shape,
            readOnly = true,
            value = formattedDate,
            label = config.label,
            textStyle = config.style,
            enabled = enable,
            supportingText = config.supportingText,
            leadingIcon = config.leadingIcon,
            trailingIcon = config.trailingIcon,
            prefix = config.prefix,
            suffix = config.suffix,
            placeholder = config.placeholder,
            onValueChange = {},
            colors = resolvedColors!!,
        )

        TextFieldType.Filled -> TextField(
            modifier = modifier.width(IntrinsicSize.Max).pointerInput(formattedDate) {
                awaitEachGesture {
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (upEvent != null) {
                        showDatePicker = true
                    }
                }
            },
            shape = shape,
            readOnly = true,
            value = formattedDate,
            label = config.label,
            textStyle = config.style,
            enabled = enable,
            supportingText = config.supportingText,
            leadingIcon = config.leadingIcon,
            trailingIcon = config.trailingIcon,
            prefix = config.prefix,
            suffix = config.suffix,
            placeholder = config.placeholder,
            onValueChange = {},
            colors = resolvedColors!!,
        )
    }

    if (showDatePicker) {
        when (datePickerStyle) {
            DatePickerStyle.Style1 -> {
                DatePickerDialog(
                    onDismiss = {
                        showDatePicker = false
                        isDialogOpen(false)
                        onDismiss()
                    },
                    dialogConfig = dialogConfig,
                    datePickerState = materialDatePickerState,
                    onDateSelected = {
                        materialDatePickerState.selectedDateMillis?.let { millis ->
                            tempDate = Instant.fromEpochMilliseconds(millis)
                                .toLocalDateTime(timeZone = TimeZone.currentSystemDefault()).date
                            showDatePicker = false
                            val selectedDate = tempDate
                            onDateSelected(selectedDate)
                        }
                    },
                    config = config,
                    colors = colors,
                )
            }

            DatePickerStyle.Style2 -> {
                NewDatePickerDialog(
                    onDismiss = {
                        showDatePicker = false
                        isDialogOpen(false)
                        onDismiss()
                    },
                    config = config,
                    dialogConfig = dialogConfig,
                    initialDate = tempDate ?: config.initDate ?: LocalDate.now(),
                    onDateSelected = { selectedLocalDate ->
                        tempDate = selectedLocalDate
                        showDatePicker = false
                        isDialogOpen(false)
                        onDateSelected(selectedLocalDate)
                    }
                )
            }
        }
    }
}
