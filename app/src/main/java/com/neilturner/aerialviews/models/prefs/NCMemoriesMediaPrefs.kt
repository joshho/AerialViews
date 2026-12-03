package com.neilturner.aerialviews.models.prefs

import com.chibatching.kotpref.KotprefModel
import com.chibatching.kotpref.enumpref.nullableEnumValuePref
import com.neilturner.aerialviews.models.enums.NCMemoriesImageType
import com.neilturner.aerialviews.models.enums.NCMemoriesVideoType
import com.neilturner.aerialviews.models.enums.ProviderMediaType

interface NCMemoriesImagePrefs {
    val includeVideos: Boolean
    val includePhotos: Boolean
}

interface NCMemoriesUrlPrefs {
    val username: String
    val password: String
    val imageType: NCMemoriesImageType?
    val videoType: NCMemoriesVideoType?
}

interface NCMemoriesRepositoryPrefs {
    val url: String
    val validateSsl: Boolean
    val username: String
    val password: String
    val selectedAlbumIds: Set<String>
    val mediaType: ProviderMediaType?
    val favoritesName: String
    val recentName: String
    val isTestConnection: Boolean
}

object NCMemoriesMediaPrefs : KotprefModel(), NCMemoriesUrlPrefs, NCMemoriesImagePrefs, NCMemoriesRepositoryPrefs {
    override val kotprefName = "${context.packageName}_preferences"

    var enabled by booleanPref(false, "ncmemories_media_enabled")
    val mediaSelection by stringSetPref("ncmemories_media_selection") {
        MediaSelection.defaultSelection
    }
    override val mediaType
        get() = MediaSelection.toMediaType(mediaSelection)
    override val includeVideos: Boolean
        get() = MediaSelection.includesVideos(mediaSelection)
    override val includePhotos: Boolean
        get() = MediaSelection.includesPhotos(mediaSelection)
    override var username by stringPref("", "ncmemories_media_username")
    override var password by stringPref("", "ncmemories_media_password")
    override var url by stringPref("", "ncmemories_media_url")
    override var validateSsl by booleanPref(true, "ncmemories_media_validate_ssl")
    override val selectedAlbumIds by stringSetPref(emptySet(), "ncmemories_media_selected_album_ids")
    var includeFavorites by stringPref("DISABLED", "ncmemories_media_include_favorites")

    /**
     * Legacy setting, a fixed number of recent photos.
     *
     * Superseded by [recentDays] and [recentPerDay], only kept as the source of the one time
     * migration to the day based selection.
     */
    var includeRecent by stringPref("DISABLED", "ncmemories_media_include_recent")

    /** Number of past calendar days to include in the recent selection, or `DISABLED`. */
    var recentDays by stringPref("DISABLED", "ncmemories_media_recent_days")

    /** Maximum number of images to include per day in the recent selection. */
    var recentPerDay by stringPref("2", "ncmemories_media_recent_per_day")

    /** Set once the legacy [includeRecent] setting has been migrated. */
    var recentSettingsMigrated by booleanPref(false, "ncmemories_media_recent_migrated")
    override val favoritesName by stringPref("Favorites", "ncmemories_media_favorites_name")
    override val recentName by stringPref("Recent", "ncmemories_media_recent_name")
    override var imageType by nullableEnumValuePref(
        NCMemoriesImageType.PREVIEW,
        "ncmemories_media_image_type",
    )
    override var videoType by nullableEnumValuePref(
        NCMemoriesVideoType.TRANSCODED,
        "ncmemories_media_video_type",
    )
    override var isTestConnection: Boolean = false

    fun settingsHash(): String = settingsHashWithPrefix("ncmemories_media_")
}
