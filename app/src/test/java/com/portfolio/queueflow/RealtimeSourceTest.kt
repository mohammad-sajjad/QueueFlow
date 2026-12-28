package com.portfolio.queueflow

import com.portfolio.queueflow.data.realtime.InProcessRealtimeSource
import com.portfolio.queueflow.domain.queue.QueueEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RealtimeSourceTest {
    @Test
    fun staleAndDuplicateEventsAreIgnored() {
        val source = InProcessRealtimeSource()
        assertTrue(source.accept(QueueEvent(2, emptyList())))
        assertFalse(source.accept(QueueEvent(1, emptyList())))
        assertFalse(source.accept(QueueEvent(2, emptyList())))
        assertEquals(2, source.events.value.version)
    }
}
