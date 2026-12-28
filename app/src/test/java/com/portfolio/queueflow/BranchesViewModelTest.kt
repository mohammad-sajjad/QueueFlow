package com.portfolio.queueflow

import com.portfolio.queueflow.data.branch.LocalBranchRepository
import com.portfolio.queueflow.feature.branches.BranchesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BranchesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun seededBranchesReplaceLoadingState() = runTest(dispatcher) {
        val viewModel = BranchesViewModel(LocalBranchRepository())
        advanceUntilIdle()
        assertFalse(viewModel.state.value.toString(), viewModel.state.value.loading)
        assertEquals("Central Clinic", viewModel.state.value.branches.first().name)
    }
}
