package com.portfolio.queueflow.data.branch

import com.portfolio.queueflow.domain.branch.Branch
import com.portfolio.queueflow.domain.branch.BranchRepository
import com.portfolio.queueflow.domain.branch.Service
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalBranchRepository @Inject constructor() : BranchRepository {
    private val branches = MutableStateFlow(listOf(
        Branch(
            id = "central",
            name = "Central Clinic",
            address = "12 Park Street",
            services = listOf(
                Service("general", "General consultation", 8),
                Service("lab", "Diagnostics", 12, remoteEligible = false),
            ),
        ),
        Branch(
            id = "north",
            name = "North Service Centre",
            address = "44 Lake Road",
            services = listOf(
                Service("support", "Customer support", 6),
            ),
        ),
    ))

    override fun observeBranches(): Flow<List<Branch>> = branches

    override suspend fun setBranchOpen(branchId: String, open: Boolean) {
        require(branches.value.any { it.id == branchId }) { "Unknown branch" }
        branches.update { items -> items.map { if (it.id == branchId) it.copy(isOpen = open) else it } }
    }
}
