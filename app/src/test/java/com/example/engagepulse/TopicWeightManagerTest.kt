package com.example.engagepulse

import com.example.engagepulse.data.local.TopicWeight
import com.example.engagepulse.data.local.TopicWeightDao
import com.example.engagepulse.data.local.TopicWeightManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TopicWeightManagerTest {
    @Test
    fun `seedTopics sets base weight without lowering`() =
        runTest {
            val dao = FakeTopicWeightDao(mapOf("science" to 10))
            val manager = TopicWeightManager(dao)

            manager.seedTopics(listOf("Science", "Technology"), baseWeight = 5)

            assertEquals(10, dao.getWeight("science"))
            assertEquals(5, dao.getWeight("technology"))
        }

    @Test
    fun `adjust updates weight`() =
        runTest {
            val dao = FakeTopicWeightDao(mapOf("health" to 2))
            val manager = TopicWeightManager(dao)

            manager.adjust("Health", 3)

            assertEquals(5, dao.getWeight("health"))
        }
}

private class FakeTopicWeightDao(
    initial: Map<String, Int> = emptyMap(),
) : TopicWeightDao {
    private val store = initial.toMutableMap()

    override suspend fun getWeight(topic: String): Int? = store[topic]

    override suspend fun upsert(weight: TopicWeight) {
        store[weight.topic] = weight.weight
    }
}
