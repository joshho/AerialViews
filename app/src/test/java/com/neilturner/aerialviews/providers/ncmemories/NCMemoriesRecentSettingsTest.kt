package com.neilturner.aerialviews.providers.ncmemories

import org.junit.jupiter.api.Assertions.assertEquals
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
    fun `uses the day based selection when a day range is set`() {
        val selection =
            NCMemoriesRecentSettings.recentSelection(
                includeRecent = "DISABLED",
                recentDays = "30",
                recentPerDay = "2",
            )

        assertEquals(RecentSelection.ByDays(days = 30, perDay = 2), selection)
    }

    @Test
    fun `uses the count based selection when no day range is set`() {
        val selection =
            NCMemoriesRecentSettings.recentSelection(
                includeRecent = "200",
                recentDays = "DISABLED",
                recentPerDay = "2",
            )

        assertEquals(RecentSelection.ByCount(count = 200), selection)
    }

    @Test
    fun `prefers the day based selection when both are set`() {
        val selection =
            NCMemoriesRecentSettings.recentSelection(
                includeRecent = "200",
                recentDays = "30",
                recentPerDay = "3",
            )

        assertEquals(RecentSelection.ByDays(days = 30, perDay = 3), selection)
    }

    @Test
    fun `falls back to the default number of images per day`() {
        val selection =
            NCMemoriesRecentSettings.recentSelection(
                includeRecent = "DISABLED",
                recentDays = "30",
                recentPerDay = "nonsense",
            )

        assertEquals(
            RecentSelection.ByDays(days = 30, perDay = NCMemoriesRecentSettings.DEFAULT_RECENT_PER_DAY),
            selection,
        )
    }

    @Test
    fun `does not select recent media when nothing is set`() {
        val selection =
            NCMemoriesRecentSettings.recentSelection(
                includeRecent = "DISABLED",
                recentDays = "DISABLED",
                recentPerDay = "2",
            )

        assertEquals(RecentSelection.Disabled, selection)
    }
}
