package com.example.engagepulse.analytics

object AnalyticsEvents {
    const val FEED_LOADED = "feed_loaded"
    const val CONTENT_OPENED = "content_opened"
    const val CONTENT_READ = "content_read"
    const val FAVORITE_TOGGLED = "favorite_toggled"
    const val SHARE_CLICKED = "share_clicked"
    const val EXPERIMENT_ASSIGNED = "experiment_assigned"
    const val EXPERIMENT_EXPOSED = "experiment_exposed"
    const val SECTION_SELECTED = "section_selected"
    const val OFFLINE_BANNER_SHOWN = "offline_banner_shown"
    const val SEARCH_OPENED = "search_opened"
    const val SEARCH_SUBMITTED = "search_submitted"
    const val SEARCH_RESULT_OPENED = "search_result_opened"
    const val COLLECTION_CREATED = "collection_created"
    const val COLLECTION_ITEM_ADDED = "collection_item_added"
    const val COLLECTION_ITEM_REMOVED = "collection_item_removed"
    const val NOTIFICATION_PREFS_SAVED = "notification_prefs_saved"
    const val ONBOARDING_COMPLETED = "onboarding_completed"
    const val PREMIUM_UPSELL_CLICKED = "premium_upsell_clicked"
}

object AnalyticsParams {
    const val ID = "id"
    const val SECTION = "section"
    const val COUNT = "count"
    const val VARIANT = "variant"
    const val QUERY = "query"
    const val IS_FAVORITE = "isFavorite"
    const val EXPERIMENT_ID = "experiment_id"
    const val SEGMENT = "segment"
    const val ENABLED = "enabled"
    const val TOPICS_COUNT = "topics_count"
    const val NOTIFICATIONS = "notifications"
    const val CONTENT_ID = "contentId"
    const val NAME = "name"
}
