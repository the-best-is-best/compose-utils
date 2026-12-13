package org.github.tbib.composeui.date_timer_pickers.dialogs.time_picker

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerColors
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDialog
import org.github.tbib.composeui.date_timer_pickers.config.ConfigTimePicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismiss: () -> Unit,
    onDateSelected: () -> Unit,
    timePickerState: TimePickerState,
    config: ConfigTimePicker,
    dialogConfig: ConfigDialog,
    colors: TimePickerColors
) {
    androidx.compose.material3.TimePickerDialog(

        modifier = dialogConfig.modifier,
        confirmButton = {
            dialogConfig.confirmButton?.let { it(onDateSelected) }
        },
        dismissButton = {
            dialogConfig.dismissButton?.let { it(onDismiss) }
        },
        onDismissRequest = onDismiss,

        title = { Text(config.title) },
        content = {
            TimePicker(
                modifier = dialogConfig.timeDialogModifier,
                state = timePickerState,
                colors = colors
            )
        }
    )
}
