package com.example.engagepulse.data.local

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TopicWeightManager
    @Inject
    constructor(
        private val dao: TopicWeightDao,
    ) {
        suspend fun seedTopics(
            topics: List<String>,
            baseWeight: Int = 5,
        ) {
            topics.map { normalize(it) }.forEach { topic ->
                val current = dao.getWeight(topic) ?: 0
                if (current < baseWeight) {
                    dao.upsert(TopicWeight(topic, baseWeight))
                }
            }
        }

        suspend fun adjust(
            topic: String,
            delta: Int,
        ) {
            val normalized = normalize(topic)
            val current = dao.getWeight(normalized) ?: 0
            dao.upsert(TopicWeight(normalized, current + delta))
        }

        private fun normalize(value: String): String {
            return value.trim().lowercase().replace(" ", "_")
        }
    }
