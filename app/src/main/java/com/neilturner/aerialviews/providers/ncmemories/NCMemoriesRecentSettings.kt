package com.neilturner.aerialviews.providers.ncmemories

import java.time.LocalDate

/**
 * Pure helpers for the "recent" selection of the Nextcloud Memories provider.
 *
 * Memories groups photos by `dayid`, which is the Unix epoch day of the local date the photo was
 * taken on (`floor(localTimestamp / 86400)`). A calendar day therefore maps directly onto
 * [LocalDate.toEpochDay], which is what the day window is built from.
 */
object NCMemoriesRecentSettings {
    /** Value used by the preferences to turn the recent selection off. */
    const val DISABLED = "DISABLED"

    /** Longest window the user can look back. */
    const val MAX_RECENT_DAYS = 365

    /** Largest number of images per day the user can ask for. */
    const val MAX_RECENT_PER_DAY = 10

    /** Number of images per day used when nothing else is configured. */
    const val DEFAULT_RECENT_PER_DAY = 2

    /**
     * The day ids of the requested window, newest day first.
     *
     * The window covers the last [days] calendar days including today, so [days] = 1 returns today
     * only and [days] = 7 returns today and the six days before it.
     */
    fun recentDayIds(
        days: Int,
        today: LocalDate,
    ): List<Long> {
        val window = days.coerceIn(0, MAX_RECENT_DAYS)
        if (window == 0) return emptyList()

        val todayId = today.toEpochDay()
        return (0 until window).map { todayId - it }
    }

    /** The oldest day id that is still part of the window. */
    fun cutoffDayId(
        days: Int,
        today: LocalDate,
    ): Long {
        val window = days.coerceIn(0, MAX_RECENT_DAYS)
        if (window == 0) return today.toEpochDay()
        return today.toEpochDay() - (window - 1)
    }

    /**
     * Maps the legacy "number of recent photos" setting onto the day based settings.
     *
     * The legacy setting asked for a fixed number of photos, the new setting asks for a number of
     * images per day. The legacy counts are mapped onto the window that keeps roughly the same
     * amount of photos spread over the calendar, so upgrading users keep a similar playlist.
     *
     * Returns null when the legacy setting was disabled or unknown.
     */
    fun legacyRecentWindow(legacyValue: String): RecentWindow? {
        val count = legacyValue.toIntOrNull() ?: return null

        return when (count) {
            100 -> RecentWindow(days = 30, perDay = 3)
            200 -> RecentWindow(days = 60, perDay = 3)
            300 -> RecentWindow(days = 90, perDay = 3)
            400 -> RecentWindow(days = 120, perDay = 3)
            else -> null
        }
    }
}

/** A "recent" selection: how many days to look back and how many images to keep per day. */
data class RecentWindow(
    val days: Int,
    val perDay: Int,
)
