package com.portfolio.queueflow.feature.branches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.queueflow.domain.branch.Branch
import com.portfolio.queueflow.domain.branch.BranchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BranchesUiState(
    val loading: Boolean = true,
    val branches: List<Branch> = emptyList(),
    val error: String? = null,
)

sealed interface BranchesUiAction {
    data object Retry : BranchesUiAction
}

@HiltViewModel
class BranchesViewModel @Inject constructor(
    private val repository: BranchRepository,
) : ViewModel() {
    private val mutable = MutableStateFlow(BranchesUiState())
    val state: StateFlow<BranchesUiState> = mutable

    init { load() }

    fun onAction(action: BranchesUiAction) {
        if (action == BranchesUiAction.Retry) load()
    }

    private fun load() {
        viewModelScope.launch {
            mutable.update { it.copy(loading = true, error = null) }
            try {
                repository.observeBranches().collect { branches ->
                    mutable.value = BranchesUiState(loading = false, branches = branches)
                }
            } catch (error: Exception) {
                mutable.update { it.copy(loading = false, error = error.message ?: "Unable to load branches") }
            }
        }
    }
}
