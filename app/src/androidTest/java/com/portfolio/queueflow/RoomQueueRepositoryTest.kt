package com.portfolio.queueflow

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.portfolio.queueflow.data.branch.LocalBranchRepository
import com.portfolio.queueflow.data.local.QueueFlowDatabase
import com.portfolio.queueflow.data.notifications.InAppNotificationSink
import com.portfolio.queueflow.data.queue.RoomQueueRepository
import com.portfolio.queueflow.data.realtime.InProcessRealtimeSource
import com.portfolio.queueflow.domain.queue.JoinQueueCommand
import com.portfolio.queueflow.domain.queue.TokenStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RoomQueueRepositoryTest {
    private lateinit var database: QueueFlowDatabase
    private lateinit var repository: RoomQueueRepository

    @Before fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            QueueFlowDatabase::class.java,
        ).build()
        repository = createRepository()
    }

    @After fun tearDown() { database.close() }

    private fun createRepository() = RoomQueueRepository(
        database = database,
        dao = database.tokens(),
        branches = LocalBranchRepository(),
        realtime = InProcessRealtimeSource(),
        notifications = InAppNotificationSink(),
    )

    @Test fun repeatedJoinHasOneActiveTokenAndRestoresFromRoom() = runBlocking {
        val command = JoinQueueCommand("central", "general", "alice", "request-1")
        val first = repository.join(command)
        val repeat = repository.join(command)
        val secondTap = repository.join(command.copy(idempotencyKey = "request-2"))
        assertEquals(first.id, repeat.id)
        assertEquals(first.id, secondTap.id)
        assertEquals(1, repository.observeTokens().first().size)
        assertEquals(first.id, createRepository().observeTokens().first().single().id)
    }

    @Test fun staffCallNextRespectsCheckInAndSerializesCurrentToken() = runBlocking {
        val lab = repository.join(JoinQueueCommand("central", "lab", "alice", "lab-1"))
        assertNull(repository.callNext("central", "lab"))
        repository.transition(lab.id, TokenStatus.CHECKED_IN)
        assertEquals(lab.id, repository.callNext("central", "lab")?.id)
        assertNull(repository.callNext("central", "lab"))
        repository.transition(lab.id, TokenStatus.SERVING)
        repository.transition(lab.id, TokenStatus.COMPLETED)
        assertNotNull(repository.join(JoinQueueCommand("central", "lab", "alice", "lab-2")))
        assertEquals(2, repository.observeTokens().first().size)
    }

    @Test fun offlineModeRetainsLastKnownToken() = runBlocking {
        repository.join(JoinQueueCommand("central", "general", "alice", "request"))
        repository.setOffline(true)
        assertTrue(repository.observeOffline().first())
        assertEquals(1, repository.observeTokens().first().size)
    }
}
