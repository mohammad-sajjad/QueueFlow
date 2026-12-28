package com.portfolio.queueflow

import com.portfolio.queueflow.data.local.toDomain
import com.portfolio.queueflow.data.local.toEntity
import com.portfolio.queueflow.domain.queue.Token
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.domain.queue.TokenTimelineEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TokenMappersTest {
    @Test
    fun timelineAndActiveSlotSurviveMapping() {
        val token = Token(
            id = "t1", branchId = "central", serviceId = "general", customerId = "alice",
            number = 1, status = TokenStatus.CHECKED_IN, version = 2, createdAtEpochMillis = 100,
            timeline = listOf(
                TokenTimelineEntry(TokenStatus.WAITING, 100),
                TokenTimelineEntry(TokenStatus.CHECKED_IN, 200),
            ),
        )
        val entity = token.toEntity("request-1")
        assertEquals("alice|central|general", entity.activeSlot)
        assertEquals(token, entity.toDomain())
        assertNull(token.copy(status = TokenStatus.COMPLETED, timeline = token.timeline + TokenTimelineEntry(TokenStatus.COMPLETED, 300)).toEntity("request-1").activeSlot)
    }
}
