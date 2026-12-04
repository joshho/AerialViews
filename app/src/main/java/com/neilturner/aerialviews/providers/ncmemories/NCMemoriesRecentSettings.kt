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
     * The recent media selection of the provider.
     *
     * There are two ways to include recent media, a fixed number of photos or a number of days
     * with a number of images per day. The day based selection wins when both of them are set.
     */
    fun recentSelection(
        includeRecent: String,
        recentDays: String,
        recentPerDay: String,
    ): RecentSelection {
        val days =
            recentDays
                .takeIf { it != DISABLED }
                ?.toIntOrNull()
                ?.takeIf { it > 0 }

        if (days != null) {
            val perDay =
                recentPerDay
                    .toIntOrNull()
                    ?.coerceIn(1, MAX_RECENT_PER_DAY)
                    ?: DEFAULT_RECENT_PER_DAY
            return RecentSelection.ByDays(days = days, perDay = perDay)
        }

        val count =
            includeRecent
                .takeIf { it != DISABLED }
                ?.toIntOrNull()
                ?.takeIf { it > 0 }

        if (count != null) {
            return RecentSelection.ByCount(count = count)
        }

        return RecentSelection.Disabled
    }
}

/** How the recent media of the Nextcloud Memories provider is selected. */
sealed interface RecentSelection {
    /** A fixed number of photos, independent of the day they were taken on. */
    data class ByCount(
        val count: Int,
    ) : RecentSelection

    /** The last [days] days, with up to [perDay] images per day. */
    data class ByDays(
        val days: Int,
        val perDay: Int,
    ) : RecentSelection

    /** Recent media is not included. */
    data object Disabled : RecentSelection
}
