package org.github.tbib.composeui.date_timer_pickers.dialogs.date_picker

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDatePicker
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDismiss: () -> Unit,
    onDateSelected: () -> Unit,
    datePickerState: DatePickerState,
    config: ConfigDatePicker,
    dialogConfig: ConfigDialog,
    colors: DatePickerColors


) {
    androidx.compose.material3.DatePickerDialog(

        modifier = dialogConfig.modifier,
        onDismissRequest = onDismiss,
        colors = colors,
        confirmButton = {
            dialogConfig.confirmButton?.let { it(onDateSelected) }
        },
        dismissButton = {
            dialogConfig.dismissButton?.let { it(onDismiss) }
        },
        content = {

            DatePicker(

                modifier = dialogConfig.dateDialogModifier,
                title = dialogConfig.title,
                headline = dialogConfig.headline,
                dateFormatter = config.dateFormatter
                    ?: remember { DatePickerDefaults.dateFormatter() },
                state = datePickerState,
                colors = colors,

                showModeToggle = false
            )

        }

    )
}
