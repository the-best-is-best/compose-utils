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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePickerColors
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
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
import org.github.tbib.tdatetimeext.extensions.formatLocalDateTime
import org.github.tbib.tdatetimeext.extensions.now
import org.github.tbib.tdatetimeext.extensions.toEpochMillisAtUtc
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDateTimePicker
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDialog
import org.github.tbib.composeui.date_timer_pickers.config.DatePickerStyle
import org.github.tbib.composeui.date_timer_pickers.config.TextFieldType
import org.github.tbib.composeui.date_timer_pickers.config.toSelectableDates
import org.github.tbib.composeui.date_timer_pickers.dialogs.date_picker.DatePickerDialog
import org.github.tbib.composeui.date_timer_pickers.dialogs.date_picker.NewDatePickerDialog
import org.github.tbib.composeui.date_timer_pickers.dialogs.time_picker.TimePickerDialog
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun TKDateTimePicker(
    modifier: Modifier = Modifier,
    onDateTimeSelected: (LocalDateTime?) -> Unit,
    config: ConfigDateTimePicker = ConfigDateTimePicker(),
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
    colorsDate: DatePickerColors = DatePickerDefaults.colors(),
    colorsTime: TimePickerColors = TimePickerDefaults.colors(),
    inputFieldColors: TextFieldColors? = null,
    textFieldType: TextFieldType = TextFieldType.Outlined,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    isDialogOpen: (Boolean) -> Unit,
    onDismissDate: () -> Unit = {},
    onDismissTime: () -> Unit = {},
    enable: Boolean = true,
    nextButton: @Composable (onClick: () -> Unit) -> Unit,
    datePickerStyle: DatePickerStyle = config.dateConfig.datePickerStyle,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var tempDate by remember { mutableStateOf<LocalDate?>(null) }
    var tempTime by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(config.dateConfig.initDate, config.timeConfig.initTime) {
        tempDate = config.dateConfig.initDate ?: LocalDate.now()
        tempTime = config.timeConfig.initTime?.let { it.hour to it.minute }
            ?: (LocalTime.now().hour to LocalTime.now().minute)
    }

    val materialDatePickerState = rememberDatePickerState(
        yearRange = config.dateConfig.yearRange,
        initialSelectedDateMillis = config.dateConfig.initDate?.toEpochMillisAtUtc(),
        selectableDates = toSelectableDates(
            minDate = config.dateConfig.minDate,
            maxDate = config.dateConfig.maxDate
        )
    )

    val materialTimeState = rememberTimePickerState(
        initialHour = config.timeConfig.initTime?.hour ?: LocalTime.now().hour,
        initialMinute = config.timeConfig.initTime?.minute ?: LocalTime.now().minute,
        is24Hour = config.timeConfig.is24Hour
    )

    LaunchedEffect(Unit) {
        tempDate = config.dateConfig.initDate ?: LocalDate.now()
        tempTime = config.timeConfig.initTime?.let { it.hour to it.minute }
            ?: (LocalTime.now().hour to LocalTime.now().minute)
    }

    val formattedDateTime by remember {
        derivedStateOf {
            tempDate?.let { date ->
                tempTime?.let { (hour, minute) ->
                    LocalDateTime(date.year, date.month, date.day, hour, minute)
                        .formatLocalDateTime(
                            withoutSeconds = true,
                            config.timeConfig.is24Hour
                        )
                }
            } ?: ""
        }
    }

    LaunchedEffect(showDatePicker || showTimePicker) {
        isDialogOpen(showDatePicker || showTimePicker)
    }

    val inputModifier = modifier.width(IntrinsicSize.Max).pointerInput(formattedDateTime) {
        awaitEachGesture {
            awaitFirstDown(pass = PointerEventPass.Initial)
            val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
            if (upEvent != null) {
                showDatePicker = true
            }
        }
    }

    val resolvedColors = when (textFieldType) {
        TextFieldType.Outlined -> inputFieldColors ?: OutlinedTextFieldDefaults.colors()
        TextFieldType.Filled -> inputFieldColors ?: TextFieldDefaults.colors()
        else -> null
    }

    when (textFieldType) {
        is TextFieldType.Custom -> textFieldType.textField(inputModifier)
        TextFieldType.Outlined -> OutlinedTextField(
            modifier = inputModifier,
            shape = shape,
            readOnly = true,
            value = formattedDateTime,
            colors = resolvedColors!!,
            textStyle = config.style,
            enabled = enable,
            supportingText = config.supportingText,
            leadingIcon = config.leadingIcon,
            trailingIcon = config.trailingIcon,
            prefix = config.prefix,
            suffix = config.suffix,
            label = config.label,
            placeholder = config.placeholder,
            onValueChange = {},
        )

        TextFieldType.Filled -> TextField(
            modifier = inputModifier,
            shape = shape,
            readOnly = true,
            value = formattedDateTime,
            colors = resolvedColors!!,
            textStyle = config.style,
            enabled = enable,
            supportingText = config.supportingText,
            leadingIcon = config.leadingIcon,
            trailingIcon = config.trailingIcon,
            prefix = config.prefix,
            suffix = config.suffix,
            label = config.label,
            placeholder = config.placeholder,
            onValueChange = {},
        )
    }

    if (showDatePicker) {
        when (datePickerStyle) {
            DatePickerStyle.Style1 -> {
                DatePickerDialog(
                    onDismiss = {
                        showDatePicker = false
                        isDialogOpen(false)
                        onDismissDate()
                    },
                    dialogConfig = dialogConfig.copy(
                        confirmButton = { onClick ->
                            nextButton(onClick)
                        }
                    ),
                    datePickerState = materialDatePickerState,
                    onDateSelected = {
                        materialDatePickerState.selectedDateMillis?.let { millis ->
                            tempDate = Instant.fromEpochMilliseconds(millis)
                                .toLocalDateTime(timeZone = TimeZone.currentSystemDefault()).date
                            showDatePicker = false
                            showTimePicker = true
                        }
                    },
                    config = config.dateConfig,
                    colors = colorsDate,
                )
            }

            DatePickerStyle.Style2 -> {
                NewDatePickerDialog(
                    onDismiss = {
                        showDatePicker = false
                        isDialogOpen(false)
                        onDismissDate()
                    },
                    config = config.dateConfig,
                    dialogConfig = dialogConfig,
                    initialDate = tempDate ?: config.dateConfig.initDate ?: LocalDate.now(),
                    onDateSelected = { selectedLocalDate ->
                        tempDate = selectedLocalDate
                        showDatePicker = false
                        showTimePicker = true
                    }
                )
            }
        }
    }

    if (showTimePicker) {
        TimePickerDialog(
            dialogConfig = dialogConfig,
            timePickerState = materialTimeState,
            onDismiss = {
                showTimePicker = false
                isDialogOpen(false)
                onDismissTime()
            },
            onDateSelected = {
                tempDate?.let { date ->
                    tempTime = materialTimeState.hour to materialTimeState.minute
                    onDateTimeSelected(
                        LocalDateTime(
                            date.year,
                            date.month,
                            date.day,
                            tempTime!!.first,
                            tempTime!!.second
                        )
                    )
                    showTimePicker = false
                    isDialogOpen(false)
                }
            },
            config = config.timeConfig,
            colors = colorsTime
        )
    }
}
