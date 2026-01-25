# Analytics Event Catalog

This catalog defines the events and parameters expected in the app. Keep names stable once released.

## Events
- feed_loaded (count, section)
- content_opened (id)
- content_read (id, section)
- favorite_toggled (id, isFavorite)
- share_clicked (id)
- experiment_assigned (experiment_id, variant, segment)
- experiment_exposed (experiment_id, variant, segment)
- section_selected (section)
- offline_banner_shown
- search_opened
- search_submitted (query)
- search_result_opened (id) [reserved]
- collection_created (name)
- collection_item_added (contentId)
- collection_item_removed (contentId)
- notification_prefs_saved (enabled, topics_count)
- onboarding_completed (topics_count, notifications)
- premium_upsell_clicked
