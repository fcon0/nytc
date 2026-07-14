package com.nytc.app.data.context

import com.nytc.app.domain.session.CalendarEvent
import com.nytc.app.domain.session.MovementLeg
import com.nytc.app.domain.session.MovementStop
import com.nytc.app.domain.session.SessionContext

class SampleContextImporter {
    fun importSampleDay(): SessionContext = SessionContext(
        sourceLabel = "NYTC sample calendar and movement history",
        importedAtLabel = "sample",
        calendarEvents = listOf(
            CalendarEvent(
                id = "cal-team-standup",
                title = "Team standup",
                startLocalTime = "09:30",
                endLocalTime = "10:00",
                calendarName = "Work",
            ),
            CalendarEvent(
                id = "cal-lunch-marta",
                title = "Lunch with Marta",
                startLocalTime = "13:00",
                endLocalTime = "14:15",
                calendarName = "Personal",
            ),
            CalendarEvent(
                id = "cal-design-review",
                title = "Design review",
                startLocalTime = "16:30",
                endLocalTime = "17:15",
                calendarName = "Work",
            ),
        ),
        movementStops = listOf(
            MovementStop(
                id = "stop-home-morning",
                label = "Home",
                startLocalTime = "07:45",
                endLocalTime = "09:05",
            ),
            MovementStop(
                id = "stop-office",
                label = "Office",
                startLocalTime = "09:30",
                endLocalTime = "12:40",
            ),
            MovementStop(
                id = "stop-brera",
                label = "Brera",
                startLocalTime = "13:05",
                endLocalTime = "14:25",
            ),
            MovementStop(
                id = "stop-home-evening",
                label = "Home",
                startLocalTime = "19:10",
                endLocalTime = "23:00",
            ),
        ),
        movementLegs = listOf(
            MovementLeg(
                id = "leg-home-office",
                fromLabel = "Home",
                toLabel = "Office",
                startLocalTime = "09:05",
                endLocalTime = "09:30",
                mode = "transit",
            ),
            MovementLeg(
                id = "leg-office-brera",
                fromLabel = "Office",
                toLabel = "Brera",
                startLocalTime = "12:40",
                endLocalTime = "13:05",
                mode = "walk",
            ),
            MovementLeg(
                id = "leg-brera-home",
                fromLabel = "Brera",
                toLabel = "Home",
                startLocalTime = "18:35",
                endLocalTime = "19:10",
                mode = "transit",
            ),
        ),
    )
}

class InMemoryContextRepository(
    private val importer: SampleContextImporter = SampleContextImporter(),
) {
    private var activeContext = SessionContext()

    fun importSampleDay(): SessionContext = importer.importSampleDay()
        .also { activeContext = it }

    fun activeContext(): SessionContext = activeContext

    fun clear() {
        activeContext = SessionContext()
    }
}
