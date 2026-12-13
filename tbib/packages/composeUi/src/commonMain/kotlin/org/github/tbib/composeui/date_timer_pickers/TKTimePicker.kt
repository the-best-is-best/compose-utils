package org.github.tbib.composeui.date_timer_pickers

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePickerColors
import androidx.compose.material3.TimePickerDefaults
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
import org.github.tbib.tdatetimeext.extensions.formatLocalTime
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDialog
import org.github.tbib.composeui.date_timer_pickers.config.ConfigTimePicker
import org.github.tbib.composeui.date_timer_pickers.config.TextFieldType
import org.github.tbib.composeui.date_timer_pickers.dialogs.time_picker.NewTimePickerDialog
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TKTimePicker(
    modifier: Modifier = Modifier,
    config: ConfigTimePicker = ConfigTimePicker(),
    dialogConfig: ConfigDialog = ConfigDialog(),
    onTimeSelected: (LocalTime?) -> Unit,
    colors: TimePickerColors = TimePickerDefaults.colors(),
    inputFieldColors: TextFieldColors? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    isDialogOpen: (Boolean) -> Unit,
    textFieldType: TextFieldType = TextFieldType.Outlined,
    onDismiss: () -> Unit = {},
    enable: Boolean = true,
) {
    var showTimePicker by remember { mutableStateOf(false) }

    val materialTimeState = rememberTimePickerState(
        initialHour = config.initTime?.hour ?: 0,
        initialMinute = config.initTime?.minute ?: 0,
        is24Hour = config.is24Hour
    )

    var tempTime by remember { mutableStateOf(config.initTime ?: LocalTime(0, 0)) }

    LaunchedEffect(config.initTime) {
        config.initTime?.let {
            materialTimeState.hour = it.hour
            materialTimeState.minute = it.minute
            tempTime = it
        }
    }

    val formattedTime by remember(tempTime, config.is24Hour) {
        derivedStateOf {
            tempTime.formatLocalTime(use24HourFormat = config.is24Hour)
        }
    }

    LaunchedEffect(showTimePicker) {
        isDialogOpen(showTimePicker)
    }

    val resolvedColors = when (textFieldType) {
        TextFieldType.Outlined -> inputFieldColors ?: OutlinedTextFieldDefaults.colors()
        TextFieldType.Filled -> inputFieldColors ?: TextFieldDefaults.colors()
        else -> null
    }

    val inputModifier = modifier
        .width(IntrinsicSize.Max)
        .pointerInput(formattedTime) {
            awaitEachGesture {
                awaitFirstDown(pass = PointerEventPass.Initial)
                val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                if (upEvent != null) {
                    showTimePicker = true
                }
            }
        }

    when (textFieldType) {
        is TextFieldType.Custom -> textFieldType.textField(inputModifier)

        TextFieldType.Outlined -> OutlinedTextField(
            modifier = inputModifier,
            shape = shape,
            readOnly = true,
            value = formattedTime,
            label = config.label,
            placeholder = config.placeholder,
            textStyle = config.style,
            enabled = enable,
            supportingText = config.supportingText,
            leadingIcon = config.leadingIcon,
            trailingIcon = config.trailingIcon,
            prefix = config.prefix,
            suffix = config.suffix,
            colors = resolvedColors!!,
            onValueChange = {},
        )

        TextFieldType.Filled -> TextField(
            modifier = inputModifier,
            shape = shape,
            readOnly = true,
            value = formattedTime,
            label = config.label,
            placeholder = config.placeholder,
            textStyle = config.style,
            enabled = enable,
            supportingText = config.supportingText,
            leadingIcon = config.leadingIcon,
            trailingIcon = config.trailingIcon,
            prefix = config.prefix,
            suffix = config.suffix,
            colors = resolvedColors!!,
            onValueChange = {},
        )
    }

    if (showTimePicker) {
        NewTimePickerDialog(
            dialogConfig = dialogConfig,
            timePickerState = materialTimeState,
            onDismiss = {
                showTimePicker = false
                isDialogOpen(false)
                onDismiss()
            },
            onConfirm = {
                val selected = LocalTime(materialTimeState.hour, materialTimeState.minute)
                tempTime = selected
                onTimeSelected(selected)
                showTimePicker = false
                isDialogOpen(false)
            },
            config = config,
        )
    }
}
