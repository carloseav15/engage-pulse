package com.example.engagepulse.analytics

object AnalyticsEvents {
    const val SCREEN_VIEW = "screen_view"
    const val CONTENT_IMPRESSION = "content_impression"
    const val CONTENT_OPEN = "content_open"
    const val FAVORITE_TOGGLE = "favorite_toggle"
    const val COLLECTION_ADD = "collection_add"
    const val EXPERIMENT_EXPOSURE = "experiment_exposure"
    const val CONVERSION_EVENT = "conversion_event"

    const val CONTENT_READ = "content_read"
    const val SHARE_CLICKED = "share_clicked"
    const val EXPERIMENT_ASSIGNED = "experiment_assigned"
    const val SECTION_SELECTED = "section_selected"
    const val OFFLINE_BANNER_SHOWN = "offline_banner_shown"
    const val SEARCH_OPENED = "search_opened"
    const val SEARCH_SUBMITTED = "search_submitted"
    const val SEARCH_RESULT_OPENED = "search_result_opened"
    const val COLLECTION_CREATED = "collection_created"
    const val COLLECTION_ITEM_REMOVED = "collection_item_removed"
    const val NOTIFICATION_PREFS_SAVED = "notification_prefs_saved"
    const val ONBOARDING_COMPLETED = "onboarding_completed"

    val ALLOWED =
        setOf(
            SCREEN_VIEW,
            CONTENT_IMPRESSION,
            CONTENT_OPEN,
            FAVORITE_TOGGLE,
            COLLECTION_ADD,
            EXPERIMENT_EXPOSURE,
            CONVERSION_EVENT,
            CONTENT_READ,
            SHARE_CLICKED,
            EXPERIMENT_ASSIGNED,
            SECTION_SELECTED,
            OFFLINE_BANNER_SHOWN,
            SEARCH_OPENED,
            SEARCH_SUBMITTED,
            SEARCH_RESULT_OPENED,
            COLLECTION_CREATED,
            COLLECTION_ITEM_REMOVED,
            NOTIFICATION_PREFS_SAVED,
            ONBOARDING_COMPLETED,
        )
}

object AnalyticsParams {
    const val ID = "id"
    const val SECTION = "section"
    const val COUNT = "count"
    const val VARIANT = "variant"
    const val QUERY = "query"
    const val IS_FAVORITE = "is_favorite"
    const val EXPERIMENT_ID = "experiment_id"
    const val SEGMENT = "segment"
    const val ENABLED = "enabled"
    const val TOPICS_COUNT = "topics_count"
    const val NOTIFICATIONS = "notifications"
    const val CONTENT_ID = "content_id"
    const val COLLECTION_ID = "collection_id"
    const val NAME = "name"
    const val SCREEN_NAME = "screen_name"
    const val SOURCE_SCREEN = "source_screen"
    const val CONVERSION_TYPE = "conversion_type"
    const val REFERRAL_CODE = "referral_code"
    const val SHARE_CHANNEL = "share_channel"
}
