package com.example

import com.example.data.EncyclopediaData
import com.example.data.MatizRepository
import com.example.data.local.MaintenanceTaskEntity
import com.example.util.DateHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun encyclopediaSearch_ignoresCroatianDiacritics() {
        val hits = EncyclopediaData.search("osiguraci", "Sve")
        assertTrue(hits.isNotEmpty())
        assertEquals("fuses", hits.first().chapter.id)

        val timingHits = EncyclopediaData.search("zupcasti", "Sve")
        assertTrue(timingHits.isNotEmpty())
        assertEquals("timing", timingHits.first().chapter.id)
    }

    @Test
    fun encyclopediaSearch_expandsSynonyms() {
        val coolingHits = EncyclopediaData.search("prokuhao", "Sve")
        assertTrue(coolingHits.any { it.chapter.id == "cooling" })

        val bulbHits = EncyclopediaData.search("zarulja", "Sve")
        assertTrue(bulbHits.any { it.chapter.id == "bulbs" })
    }

    @Test
    fun taskStatus_detectsDueByDaysAndKm() {
        val oilTask = MaintenanceTaskEntity(
            id = "oil",
            title = "Ulje",
            category = "Servis i mehanika",
            intervalDays = 365,
            intervalKm = 10000,
            lastDoneDate = "2026-01-01",
            lastDoneKm = 140000,
            notes = ""
        )
        val notDue = MatizRepository.computeTaskStatus(oilTask, currentKm = 145000, todayIso = "2026-06-01")
        assertFalse(notDue.isDue)
        assertEquals(5000, notDue.kmRemaining)

        val dueByKm = MatizRepository.computeTaskStatus(oilTask, currentKm = 149600, todayIso = "2026-06-01")
        assertTrue(dueByKm.isDue)
        assertEquals(400, dueByKm.kmRemaining)
    }

    @Test
    fun dateHelper_formatsCroatianDate() {
        assertEquals("06.12.2026.", DateHelper.formatHrDate("2026-12-06"))
    }
}
