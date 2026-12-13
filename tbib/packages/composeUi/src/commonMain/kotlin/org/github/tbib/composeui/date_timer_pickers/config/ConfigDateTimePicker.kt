package org.github.tbib.composeui.date_timer_pickers.config

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
class ConfigDateTimePicker(
    val dateConfig: ConfigDatePicker = ConfigDatePicker(),
    val timeConfig: ConfigTimePicker = ConfigTimePicker(),
    val label: @Composable (() -> Unit)? = null,
    val placeholder: @Composable (() -> Unit)? = null,
    val style: TextStyle = TextStyle(fontSize = 20.sp, color = Color.Unspecified),
    val supportingText: @Composable (() -> Unit)? = null,
    val leadingIcon: @Composable (() -> Unit)? = null,
    val trailingIcon: @Composable (() -> Unit)? = null,
    val prefix: @Composable (() -> Unit)? = null,
    val suffix: @Composable (() -> Unit)? = null,
)
