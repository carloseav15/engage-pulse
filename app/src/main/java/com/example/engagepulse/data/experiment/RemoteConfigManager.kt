package com.example.engagepulse.data.experiment

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class RemoteConfigFlags(
    val experimentsEnabled: Boolean,
    val experimentsKillSwitch: Boolean,
    val homeVariantOverride: Variant?,
    val homeExperimentRolloutPercent: Int,
    val homeExperimentLocaleAllowlist: Set<String>,
    val showSponsoredCard: Boolean,
    val showContinueChip: Boolean,
    val enableSearch: Boolean,
    val feedCardDensity: FeedCardDensity,
    val offlineBannerEnabled: Boolean,
    val premiumUpsellEnabled: Boolean,
)

enum class FeedCardDensity {
    Compact,
    Standard,
}

interface RemoteConfigRepository {
    val flagsFlow: StateFlow<RemoteConfigFlags>

    fun refresh()
}

@Singleton
class RemoteConfigManager
    @Inject
    constructor(
        private val remoteConfig: FirebaseRemoteConfig,
    ) : RemoteConfigRepository {
        private val _flags = MutableStateFlow(defaultFlags())
        override val flagsFlow: StateFlow<RemoteConfigFlags> = _flags.asStateFlow()

        fun initialize() {
            val settings =
                FirebaseRemoteConfigSettings.Builder()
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
            _flags.value =
                RemoteConfigFlags(
                    experimentsEnabled = remoteConfig.getBoolean(KEY_EXPERIMENTS_ENABLED),
                    experimentsKillSwitch = remoteConfig.getBoolean(KEY_EXPERIMENTS_KILL_SWITCH),
                    homeVariantOverride = parseVariant(remoteConfig.getString(KEY_HOME_VARIANT)),
                    homeExperimentRolloutPercent = parsePercent(remoteConfig.getLong(KEY_HOME_ROLLOUT_PERCENT)),
                    homeExperimentLocaleAllowlist = parseAllowlist(remoteConfig.getString(KEY_HOME_LOCALE_ALLOWLIST)),
                    showSponsoredCard = remoteConfig.getBoolean(KEY_SHOW_SPONSORED),
                    showContinueChip = remoteConfig.getBoolean(KEY_SHOW_CONTINUE),
                    enableSearch = remoteConfig.getBoolean(KEY_ENABLE_SEARCH),
                    feedCardDensity = parseDensity(remoteConfig.getString(KEY_FEED_DENSITY)),
                    offlineBannerEnabled = remoteConfig.getBoolean(KEY_OFFLINE_BANNER),
                    premiumUpsellEnabled = remoteConfig.getBoolean(KEY_PREMIUM_UPSELL),
                )
        }

        private fun defaultFlags(): RemoteConfigFlags =
            RemoteConfigFlags(
                experimentsEnabled = true,
                experimentsKillSwitch = false,
                homeVariantOverride = null,
                homeExperimentRolloutPercent = 100,
                homeExperimentLocaleAllowlist = emptySet(),
                showSponsoredCard = true,
                showContinueChip = true,
                enableSearch = false,
                feedCardDensity = FeedCardDensity.Standard,
                offlineBannerEnabled = true,
                premiumUpsellEnabled = false,
            )

        private fun defaultDefaults(): Map<String, Any> =
            mapOf(
                KEY_EXPERIMENTS_ENABLED to true,
                KEY_EXPERIMENTS_KILL_SWITCH to false,
                KEY_HOME_VARIANT to "",
                KEY_HOME_ROLLOUT_PERCENT to 100,
                KEY_HOME_LOCALE_ALLOWLIST to "",
                KEY_SHOW_SPONSORED to true,
                KEY_SHOW_CONTINUE to true,
                KEY_ENABLE_SEARCH to false,
                KEY_FEED_DENSITY to "standard",
                KEY_OFFLINE_BANNER to true,
                KEY_PREMIUM_UPSELL to false,
            )

        private fun parseVariant(value: String): Variant? =
            when (value.trim().uppercase()) {
                "A" -> Variant.A
                "B" -> Variant.B
                else -> null
            }

        private fun parseDensity(value: String): FeedCardDensity =
            when (value.trim().lowercase()) {
                "compact" -> FeedCardDensity.Compact
                else -> FeedCardDensity.Standard
            }

        private fun parsePercent(value: Long): Int {
            return value.coerceIn(0, 100).toInt()
        }

        private fun parseAllowlist(value: String): Set<String> {
            return value.split(",")
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .toSet()
        }

        companion object {
            const val KEY_EXPERIMENTS_ENABLED = "experiments_enabled"
            const val KEY_EXPERIMENTS_KILL_SWITCH = "experiments_kill_switch"
            const val KEY_HOME_VARIANT = "home_variant"
            const val KEY_HOME_ROLLOUT_PERCENT = "home_experiment_rollout_percent"
            const val KEY_HOME_LOCALE_ALLOWLIST = "home_experiment_locale_allowlist"
            const val KEY_SHOW_SPONSORED = "show_sponsored_card"
            const val KEY_SHOW_CONTINUE = "show_continue_chip"
            const val KEY_ENABLE_SEARCH = "enable_search"
            const val KEY_FEED_DENSITY = "feed_card_density"
            const val KEY_OFFLINE_BANNER = "offline_banner_enabled"
            const val KEY_PREMIUM_UPSELL = "premium_upsell_enabled"
        }
    }
