package com.portfolio.queueflow.feature.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.queueflow.domain.branch.Branch
import com.portfolio.queueflow.domain.branch.BranchRepository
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

data class StaffUiState(
    val loading: Boolean = true,
    val branches: List<Branch> = emptyList(),
    val tokens: List<Token> = emptyList(),
    val busy: Boolean = false,
    val error: String? = null,
)

sealed interface StaffUiAction {
    data class CallNext(val branchId: String, val serviceId: String) : StaffUiAction
    data class Transition(val tokenId: String, val status: TokenStatus) : StaffUiAction
    data class AddDemoCustomer(val branchId: String, val serviceId: String) : StaffUiAction
    data class SetBranchOpen(val branchId: String, val open: Boolean) : StaffUiAction
}

sealed interface StaffUiEffect {
    data class Message(val text: String) : StaffUiEffect
}

@HiltViewModel
class StaffViewModel @Inject constructor(
    private val queue: QueueRepository,
    private val branches: BranchRepository,
) : ViewModel() {
    private val mutable = MutableStateFlow(StaffUiState())
    val state: StateFlow<StaffUiState> = mutable
    private val effectsChannel = Channel<StaffUiEffect>(Channel.BUFFERED)
    val effects = effectsChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                branches.observeBranches().collect { value -> mutable.update { it.copy(branches = value, loading = false) } }
            } catch (error: Exception) {
                mutable.update { it.copy(error = error.message ?: "Unable to load branches", loading = false) }
            }
        }
        viewModelScope.launch {
            try {
                queue.observeTokens().collect { value -> mutable.update { it.copy(tokens = value, loading = false) } }
            } catch (error: Exception) {
                mutable.update { it.copy(error = error.message ?: "Unable to load queue", loading = false) }
            }
        }
    }

    fun onAction(action: StaffUiAction) {
        if (mutable.value.busy) return
        viewModelScope.launch {
            mutable.update { it.copy(busy = true) }
            try {
                when (action) {
                    is StaffUiAction.CallNext -> if (queue.callNext(action.branchId, action.serviceId) == null) {
                        effectsChannel.send(StaffUiEffect.Message("No eligible token"))
                    }
                    is StaffUiAction.Transition -> queue.transition(action.tokenId, action.status)
                    is StaffUiAction.AddDemoCustomer -> {
                        val id = UUID.randomUUID().toString()
                        queue.join(JoinQueueCommand(action.branchId, action.serviceId, id, id))
                    }
                    is StaffUiAction.SetBranchOpen -> branches.setBranchOpen(action.branchId, action.open)
                }
            } catch (error: Exception) {
                effectsChannel.send(StaffUiEffect.Message(error.message ?: "Action failed"))
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }
}
