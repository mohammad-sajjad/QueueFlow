package com.portfolio.queueflow.domain.branch

import kotlinx.coroutines.flow.Flow


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: BranchRepository class.
 */
interface BranchRepository {
    fun observeBranches(): Flow<List<Branch>>
    suspend fun setBranchOpen(branchId: String, open: Boolean)
}
