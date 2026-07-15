package com.nytc.app.data

import com.nytc.app.data.context.SampleContextImporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleContextImporterTest {
    @Test
    fun `sample import includes calendar events and movement history`() {
        val context = SampleContextImporter().importSampleDay()
        assertEquals(3, context.calendarEvents.size)
        assertEquals(4, context.movementStops.size)
        assertEquals(3, context.movementLegs.size)
        assertTrue(context.calendarEvents.any { it.title == "Team standup" })
        assertTrue(context.movementStops.any { it.label == "Brera" })
        assertTrue(context.hasClues)
    }
}
