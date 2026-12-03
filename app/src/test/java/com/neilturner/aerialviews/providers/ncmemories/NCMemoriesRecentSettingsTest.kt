package com.neilturner.aerialviews.providers.ncmemories

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class NCMemoriesRecentSettingsTest {
    private val today = LocalDate.of(2023, 8, 27)

    @Test
    fun `returns the day ids of the window newest first`() {
        val dayIds = NCMemoriesRecentSettings.recentDayIds(3, today)

        assertEquals(
            listOf(today.toEpochDay(), today.toEpochDay() - 1, today.toEpochDay() - 2),
            dayIds,
        )
    }

    @Test
    fun `returns today only for a one day window`() {
        val dayIds = NCMemoriesRecentSettings.recentDayIds(1, today)

        assertEquals(listOf(today.toEpochDay()), dayIds)
    }

    @Test
    fun `returns no days for a disabled window`() {
        assertTrue(NCMemoriesRecentSettings.recentDayIds(0, today).isEmpty())
    }

    @Test
    fun `clamps the window to the maximum number of days`() {
        val dayIds = NCMemoriesRecentSettings.recentDayIds(1000, today)

        assertEquals(NCMemoriesRecentSettings.MAX_RECENT_DAYS, dayIds.size)
        assertEquals(today.toEpochDay(), dayIds.first())
        assertEquals(today.toEpochDay() - (NCMemoriesRecentSettings.MAX_RECENT_DAYS - 1), dayIds.last())
    }

    @Test
    fun `cutoff is the oldest day of the window`() {
        assertEquals(today.toEpochDay() - 6, NCMemoriesRecentSettings.cutoffDayId(7, today))
    }

    @Test
    fun `maps the legacy counts onto a day based window`() {
        assertEquals(RecentWindow(days = 30, perDay = 3), NCMemoriesRecentSettings.legacyRecentWindow("100"))
        assertEquals(RecentWindow(days = 60, perDay = 3), NCMemoriesRecentSettings.legacyRecentWindow("200"))
        assertEquals(RecentWindow(days = 90, perDay = 3), NCMemoriesRecentSettings.legacyRecentWindow("300"))
        assertEquals(RecentWindow(days = 120, perDay = 3), NCMemoriesRecentSettings.legacyRecentWindow("400"))
    }

    @Test
    fun `does not map a disabled or unknown legacy setting`() {
        assertNull(NCMemoriesRecentSettings.legacyRecentWindow("DISABLED"))
        assertNull(NCMemoriesRecentSettings.legacyRecentWindow("42"))
        assertNull(NCMemoriesRecentSettings.legacyRecentWindow(""))
    }
}
