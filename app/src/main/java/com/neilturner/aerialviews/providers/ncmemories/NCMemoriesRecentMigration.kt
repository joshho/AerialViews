package com.neilturner.aerialviews.providers.ncmemories

import com.neilturner.aerialviews.models.prefs.NCMemoriesMediaPrefs
import timber.log.Timber

/**
 * One time migration of the legacy "number of recent photos" setting to the new day based
 * settings.
 *
 * The legacy setting is superseded by "recent days" and "recent images per day". Without a
 * migration the recent selection would silently disappear for existing users, so the legacy
 * count is mapped onto the closest day based window once and the result is remembered.
 */
object NCMemoriesRecentMigration {
    /**
     * Applies the migration if it has not been applied yet. Safe to call on every fetch.
     */
    fun applyIfNeeded(prefs: NCMemoriesMediaPrefs) {
        if (prefs.recentSettingsMigrated) return

        val legacyValue = prefs.includeRecent
        val window = NCMemoriesRecentSettings.legacyRecentWindow(legacyValue)
        if (window != null) {
            prefs.recentDays = window.days.toString()
            prefs.recentPerDay = window.perDay.toString()
            Timber.i("Migrated legacy recent setting '$legacyValue' to ${window.days} days, ${window.perDay} images per day")
        } else {
            Timber.i("Legacy recent setting '$legacyValue' does not need a migration")
        }

        prefs.recentSettingsMigrated = true
    }
}
