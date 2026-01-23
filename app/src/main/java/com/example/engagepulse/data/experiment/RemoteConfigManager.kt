package com.example.engagepulse.data.experiment

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class RemoteConfigFlags(
    val homeVariantOverride: Variant?,
    val showSponsoredCard: Boolean,
    val showContinueChip: Boolean,
    val enableSearch: Boolean,
    val feedCardDensity: FeedCardDensity,
    val offlineBannerEnabled: Boolean
)

enum class FeedCardDensity {
    Compact,
    Standard
}

interface RemoteConfigRepository {
    val flagsFlow: StateFlow<RemoteConfigFlags>
    fun refresh()
}

@Singleton
class RemoteConfigManager @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig
) : RemoteConfigRepository {
    private val _flags = MutableStateFlow(defaultFlags())
    override val flagsFlow: StateFlow<RemoteConfigFlags> = _flags.asStateFlow()

    fun initialize() {
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600)
            .build()
        remoteConfig.setConfigSettingsAsync(settings)
        remoteConfig.setDefaultsAsync(defaultDefaults())
        refresh()
    }

    override fun refresh() {
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener { updateFlags() }
    }

    private fun updateFlags() {
        _flags.value = RemoteConfigFlags(
            homeVariantOverride = parseVariant(remoteConfig.getString(KEY_HOME_VARIANT)),
            showSponsoredCard = remoteConfig.getBoolean(KEY_SHOW_SPONSORED),
            showContinueChip = remoteConfig.getBoolean(KEY_SHOW_CONTINUE),
            enableSearch = remoteConfig.getBoolean(KEY_ENABLE_SEARCH),
            feedCardDensity = parseDensity(remoteConfig.getString(KEY_FEED_DENSITY)),
            offlineBannerEnabled = remoteConfig.getBoolean(KEY_OFFLINE_BANNER)
        )
    }

    private fun defaultFlags(): RemoteConfigFlags = RemoteConfigFlags(
        homeVariantOverride = null,
        showSponsoredCard = true,
        showContinueChip = true,
        enableSearch = false,
        feedCardDensity = FeedCardDensity.Standard,
        offlineBannerEnabled = true
    )

    private fun defaultDefaults(): Map<String, Any> = mapOf(
        KEY_HOME_VARIANT to "",
        KEY_SHOW_SPONSORED to true,
        KEY_SHOW_CONTINUE to true,
        KEY_ENABLE_SEARCH to false,
        KEY_FEED_DENSITY to "standard",
        KEY_OFFLINE_BANNER to true
    )

    private fun parseVariant(value: String): Variant? = when (value.trim().uppercase()) {
        "A" -> Variant.A
        "B" -> Variant.B
        else -> null
    }

    private fun parseDensity(value: String): FeedCardDensity = when (value.trim().lowercase()) {
        "compact" -> FeedCardDensity.Compact
        else -> FeedCardDensity.Standard
    }

    companion object {
        const val KEY_HOME_VARIANT = "home_variant"
        const val KEY_SHOW_SPONSORED = "show_sponsored_card"
        const val KEY_SHOW_CONTINUE = "show_continue_chip"
        const val KEY_ENABLE_SEARCH = "enable_search"
        const val KEY_FEED_DENSITY = "feed_card_density"
        const val KEY_OFFLINE_BANNER = "offline_banner_enabled"
    }
}
