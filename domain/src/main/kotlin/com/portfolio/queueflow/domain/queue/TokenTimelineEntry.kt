package com.portfolio.queueflow.domain.queue


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: TokenTimelineEntry class.
 */
data class TokenTimelineEntry(
    val status: TokenStatus,
    val occurredAtEpochMillis: Long,
)