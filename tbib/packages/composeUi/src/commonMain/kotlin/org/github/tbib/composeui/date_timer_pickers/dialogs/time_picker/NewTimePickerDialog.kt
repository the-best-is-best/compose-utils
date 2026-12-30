package org.github.tbib.composeui.date_timer_pickers.dialogs.time_picker

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.filled.Keyboard
import org.github.tbib.composeui.internal.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.github.tbib.composeui.date_timer_pickers.config.ConfigDialog
import org.github.tbib.composeui.date_timer_pickers.config.ConfigTimePicker
import org.github.tbib.composeui.date_timer_pickers.dialogs.PickerDoneButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    timePickerState: TimePickerState,
    config: ConfigTimePicker = ConfigTimePicker(),
    dialogConfig: ConfigDialog = ConfigDialog(),
) {
    var showDial by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()

    val containerBg = if (isDark) Color(0xFF242426) else Color.White
    val textPrimary = if (isDark) Color.White else Color.Black
    val doneButtonBg = Color.Black
    val doneButtonText = Color.White
    val dialBg = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)

    val timePickerColors = TimePickerDefaults.colors(
        clockDialColor = dialBg,
        clockDialSelectedContentColor = Color.White,
        clockDialContentColor = textPrimary,
        selectorColor = Color(0xFF155DFC),
        containerColor = containerBg,
        periodSelectorBorderColor = if (isDark) Color(0xFF38383A) else Color(0xFFE5E5EA),
        periodSelectorSelectedContainerColor = Color(0xFF155DFC).copy(alpha = 0.15f),
        periodSelectorContainerColor = dialBg,
        periodSelectorSelectedContentColor = Color(0xFF155DFC),
        periodSelectorContentColor = textPrimary,
        timeSelectorSelectedContainerColor = Color(0xFF155DFC).copy(alpha = 0.15f),
        timeSelectorContainerColor = dialBg,
        timeSelectorSelectedContentColor = Color(0xFF155DFC),
        timeSelectorContentColor = textPrimary,
    )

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
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Title Header matching NewDatePickerDialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (config.title.isNotBlank()) config.title else "Select Time",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // TimePicker / TimeInput Content
                if (showDial) {
                    TimePicker(
                        modifier = dialogConfig.timeDialogModifier,
                        state = timePickerState,
                        colors = timePickerColors,
                    )
                } else {
                    TimeInput(
                        modifier = dialogConfig.timeDialogModifier,
                        state = timePickerState,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { showDial = !showDial }) {
                        Icon(
                            imageVector = if (showDial) Icons.Default.Keyboard else Icons.Default.Schedule,
                            contentDescription = "Toggle Time Picker Mode",
                            tint = textPrimary,
                        )
                    }

                    if (dialogConfig.confirmButton != null) {
                        dialogConfig.confirmButton.invoke {
                            onConfirm()
                        }
                    } else {
                        PickerDoneButton(
                            text = "Done",
                            onClick = onConfirm,
                            backgroundColor = doneButtonBg,
                            textColor = doneButtonText,
                        )
                    }
                }
            }
        }
    }
}
