package org.github.tbib.composeui.date_timer_pickers.config

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Immutable
data class ConfigDialog(
    val modifier: Modifier = Modifier,
    val dateDialogModifier: Modifier = Modifier.padding(top = 20.dp),
    val timeDialogModifier: Modifier = Modifier,
    val title: @Composable (() -> Unit)? = null,
    val headline: @Composable (() -> Unit)? = null,
    val confirmButton: @Composable ((onClick: () -> Unit) -> Unit)? = null,
    val dismissButton: @Composable ((onClick: () -> Unit) -> Unit)? = null,

    )
