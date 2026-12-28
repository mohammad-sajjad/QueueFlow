package com.portfolio.queueflow.domain.queue


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: Token class.
 */

data class Token(
    val id: String,
    val branchId: String,
    val serviceId: String,
    val customerId: String,
    val number: Int,
    val status: TokenStatus,
    val version: Long,
    val createdAtEpochMillis: Long,
    val timeline: List<TokenTimelineEntry> = listOf(
        TokenTimelineEntry(status, createdAtEpochMillis)
    ),
) {
    init {
        require(id.isNotBlank())
        require(branchId.isNotBlank())
        require(serviceId.isNotBlank())
        require(customerId.isNotBlank())
        require(number > 0)
        require(version >= 0)
        require(timeline.isNotEmpty())
        require(timeline.last().status == status)
    }
}