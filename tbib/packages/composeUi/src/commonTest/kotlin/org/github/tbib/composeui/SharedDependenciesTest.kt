package org.github.tbib.composeui

import kotlin.test.Test
import kotlin.test.assertEquals
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import org.github.tbib.composeui.internal.icons.Icons
import org.github.tbib.composeui.internal.icons.filled.Check
import org.github.tbib.composeui.internal.icons.outlined.Search
import org.github.tbib.composeui.internal.icons.automirrored.filled.KeyboardArrowLeft
import org.github.tbib.tdatetimeext.extensions.withYear

class SharedDependenciesTest {
    @Test
    fun vectorsComeFromSharedOfficialSources() {
        assertEquals("Filled.Check", Icons.Default.Check.name)
        assertEquals("Outlined.Search", Icons.Outlined.Search.name)
        assertEquals(24.dp, Icons.AutoMirrored.Filled.KeyboardArrowLeft.defaultWidth)
    }

    @Test
    fun canonicalDateTimeExtensionsAreAvailable() {
        assertEquals(LocalDate(2023, 2, 28), LocalDate(2024, 2, 29).withYear(2023))
    }
}
