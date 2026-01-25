package com.example.engagepulse.data.monetization

data class PremiumTier(
    val id: String,
    val title: String,
    val price: String,
    val cadence: String,
    val highlight: String? = null,
    val perks: List<String>,
)

object PremiumCatalog {
    val tiers =
        listOf(
            PremiumTier(
                id = "monthly",
                title = "Monthly",
                price = "$4.99",
                cadence = "per month",
                perks =
                    listOf(
                        "No sponsored cards",
                        "Collections sync",
                        "Priority alerts",
                    ),
            ),
            PremiumTier(
                id = "annual",
                title = "Annual",
                price = "$39.99",
                cadence = "per year",
                highlight = "Best value",
                perks =
                    listOf(
                        "Save 33% vs monthly",
                        "No sponsored cards",
                        "Collections sync",
                        "Priority alerts",
                    ),
            ),
        )
}
