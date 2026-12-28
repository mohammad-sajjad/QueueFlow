package com.portfolio.queueflow.feature.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.queueflow.data.checkin.BranchCodeScanner
import com.portfolio.queueflow.data.notifications.NotificationSink
import com.portfolio.queueflow.domain.queue.JoinQueueCommand
import com.portfolio.queueflow.domain.queue.QueueRepository
import com.portfolio.queueflow.domain.queue.Token
import com.portfolio.queueflow.domain.queue.TokenStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

const val DEMO_CUSTOMER_ID = "demo-customer"

data class CustomerQueueUiState(
    val loading: Boolean = true,
    val tokens: List<Token> = emptyList(),
    val offline: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
    val notification: String? = null,
)

sealed interface CustomerQueueUiAction {
    data class Join(val branchId: String, val serviceId: String) : CustomerQueueUiAction
    data class Cancel(val tokenId: String) : CustomerQueueUiAction
    data class CheckIn(val tokenId: String, val code: String) : CustomerQueueUiAction
    data class SetOffline(val value: Boolean) : CustomerQueueUiAction
}

sealed interface CustomerQueueUiEffect {
    data object Joined : CustomerQueueUiEffect
    data object CheckedIn : CustomerQueueUiEffect
    data class Message(val text: String) : CustomerQueueUiEffect
}

@HiltViewModel
class CustomerQueueViewModel @Inject constructor(
    private val repository: QueueRepository,
    private val scanner: BranchCodeScanner,
    notifications: NotificationSink,
) : ViewModel() {
    private val mutable = MutableStateFlow(CustomerQueueUiState())
    val state: StateFlow<CustomerQueueUiState> = mutable
    private val effectsChannel = Channel<CustomerQueueUiEffect>(Channel.BUFFERED)
    val effects = effectsChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                repository.observeTokens().collect { tokens ->
                    mutable.update { it.copy(loading = false, tokens = tokens, error = null) }
                }
            } catch (error: Exception) {
                mutable.update { it.copy(loading = false, error = error.message ?: "Unable to load queue") }
            }
        }
        viewModelScope.launch { repository.observeOffline().collect { offline -> mutable.update { it.copy(offline = offline) } } }
        viewModelScope.launch { notifications.latest.collect { notification -> mutable.update { it.copy(notification = notification) } } }
    }

    fun onAction(action: CustomerQueueUiAction) {
        if (mutable.value.busy) return
        viewModelScope.launch {
            mutable.update { it.copy(busy = true) }
            try {
                when (action) {
                    is CustomerQueueUiAction.Join -> {
                        repository.join(JoinQueueCommand(action.branchId, action.serviceId, DEMO_CUSTOMER_ID, UUID.randomUUID().toString()))
                        effectsChannel.send(CustomerQueueUiEffect.Joined)
                    }
                    is CustomerQueueUiAction.Cancel -> repository.transition(action.tokenId, TokenStatus.CANCELLED)
                    is CustomerQueueUiAction.CheckIn -> {
                        val token = mutable.value.tokens.firstOrNull { it.id == action.tokenId }
                            ?: error("Token not found")
                        require(scanner.branchId(action.code) == token.branchId) { "Code does not match branch" }
                        repository.transition(token.id, TokenStatus.CHECKED_IN)
                        effectsChannel.send(CustomerQueueUiEffect.CheckedIn)
                    }
                    is CustomerQueueUiAction.SetOffline -> repository.setOffline(action.value)
                }
            } catch (error: Exception) {
                effectsChannel.send(CustomerQueueUiEffect.Message(error.message ?: "Action failed"))
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }
}
