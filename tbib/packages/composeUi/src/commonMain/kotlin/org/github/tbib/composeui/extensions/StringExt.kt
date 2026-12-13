package org.github.tbib.composeui.extensions

import androidx.compose.ui.text.input.KeyboardType

fun String.sanitized(removeSpacing: Boolean, keyboardType: KeyboardType): String {
    val isNumericType = keyboardType in listOf(
        KeyboardType.Number,
        KeyboardType.Phone,
        KeyboardType.NumberPassword,
        KeyboardType.Decimal
    )

    return when {
        // Strict numeric handling
        isNumericType -> this.replace(Regex("[^0-9]"), "")

        // Handle explicit spacing removal for non-numeric fields
        removeSpacing -> this.replace(Regex("[\\s\\n]"), "")

        // Default: Alphanumeric + space + dash + underscore
        else -> this.replace(Regex("[^A-Za-z0-9 \\-_]"), "")
    }
}
