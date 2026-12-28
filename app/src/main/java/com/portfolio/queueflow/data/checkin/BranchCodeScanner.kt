package com.portfolio.queueflow.data.checkin

import javax.inject.Inject

interface BranchCodeScanner {
    fun branchId(raw: String): String?
}

class ManualBranchCodeScanner @Inject constructor() : BranchCodeScanner {
    override fun branchId(raw: String): String? = raw.trim()
        .removePrefix("queueflow://branch/")
        .takeIf { it in setOf("central", "north") }
}
