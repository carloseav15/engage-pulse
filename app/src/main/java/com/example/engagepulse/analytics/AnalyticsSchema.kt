package com.example.engagepulse.analytics

object AnalyticsSchema {
    private val requiredParamsByEvent =
        mapOf(
            AnalyticsEvents.SCREEN_VIEW to setOf(AnalyticsParams.SCREEN_NAME),
            AnalyticsEvents.CONTENT_IMPRESSION to
                setOf(
                    AnalyticsParams.SCREEN_NAME,
                    AnalyticsParams.COUNT,
                ),
            AnalyticsEvents.CONTENT_OPEN to
                setOf(
                    AnalyticsParams.CONTENT_ID,
                    AnalyticsParams.SOURCE_SCREEN,
                ),
            AnalyticsEvents.FAVORITE_TOGGLE to
                setOf(
                    AnalyticsParams.CONTENT_ID,
                    AnalyticsParams.IS_FAVORITE,
                    AnalyticsParams.SOURCE_SCREEN,
                ),
            AnalyticsEvents.COLLECTION_ADD to
                setOf(
                    AnalyticsParams.CONTENT_ID,
                    AnalyticsParams.COLLECTION_ID,
                ),
            AnalyticsEvents.EXPERIMENT_EXPOSURE to
                setOf(
                    AnalyticsParams.EXPERIMENT_ID,
                    AnalyticsParams.VARIANT,
                ),
            AnalyticsEvents.CONVERSION_EVENT to
                setOf(
                    AnalyticsParams.CONVERSION_TYPE,
                    AnalyticsParams.SCREEN_NAME,
                ),
        )

    fun validate(
        eventName: String,
        params: Map<String, String>,
    ): ValidationResult {
        val required = requiredParamsByEvent[eventName] ?: emptySet()
        val missing = required.filter { key -> params[key].isNullOrBlank() }
        return if (missing.isEmpty()) ValidationResult.Valid else ValidationResult.Invalid(missing)
    }

    sealed class ValidationResult {
        data object Valid : ValidationResult()

        data class Invalid(
            val missing: List<String>,
        ) : ValidationResult()
    }
}
