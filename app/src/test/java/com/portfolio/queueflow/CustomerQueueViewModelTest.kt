package com.portfolio.queueflow

import com.portfolio.queueflow.data.checkin.ManualBranchCodeScanner
import com.portfolio.queueflow.data.notifications.InAppNotificationSink
import com.portfolio.queueflow.domain.queue.JoinQueueCommand
import com.portfolio.queueflow.domain.queue.QueueEvent
import com.portfolio.queueflow.domain.queue.QueueRepository
import com.portfolio.queueflow.domain.queue.Token
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.feature.queue.CustomerQueueUiAction
import com.portfolio.queueflow.feature.queue.CustomerQueueUiEffect
import com.portfolio.queueflow.feature.queue.CustomerQueueViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CustomerQueueViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun restoresCachedTokenAndDisplaysOfflineState() = runTest(dispatcher) {
        val repository = FakeQueueRepository()
        val viewModel = CustomerQueueViewModel(repository, ManualBranchCodeScanner(), InAppNotificationSink())
        advanceUntilIdle()
        assertFalse(viewModel.state.value.loading)
        repository.tokens.value = listOf(sampleToken())
        repository.offline.value = true
        advanceUntilIdle()
        assertEquals("token-1", viewModel.state.value.tokens.single().id)
        assertTrue(viewModel.state.value.offline)
    }

    @Test fun joinEmitsOneTimeNavigationEffect() = runTest(dispatcher) {
        val repository = FakeQueueRepository()
        val viewModel = CustomerQueueViewModel(repository, ManualBranchCodeScanner(), InAppNotificationSink())
        advanceUntilIdle()
        viewModel.onAction(CustomerQueueUiAction.Join("central", "general"))
        advanceUntilIdle()
        assertEquals(1, repository.tokens.value.size)
        assertEquals(CustomerQueueUiEffect.Joined, viewModel.effects.first())
        assertFalse(viewModel.state.value.busy)
    }

    private fun sampleToken() = Token("token-1", "central", "general", "demo-customer", 1, TokenStatus.WAITING, 1, 1)

    private inner class FakeQueueRepository : QueueRepository {
        val tokens = MutableStateFlow<List<Token>>(emptyList())
        val offline = MutableStateFlow(false)
        override fun observeTokens() = tokens
        override fun observeEvents() = tokens.map { QueueEvent(it.maxOfOrNull(Token::version) ?: 0, it) }
        override fun observeOffline() = offline
        override suspend fun setOffline(offline: Boolean) { this.offline.value = offline }
        override suspend fun join(command: JoinQueueCommand): Token = sampleToken().also { tokens.value = listOf(it) }
        override suspend fun callNext(branchId: String, serviceId: String): Token? = null
        override suspend fun transition(tokenId: String, targetStatus: TokenStatus): Token = sampleToken().copy(status = targetStatus)
    }
}
