package com.portfolio.queueflow.domain.queue


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: JoinQueueCommand class.
 */
data class JoinQueueCommand(
    val branchId: String,
    val serviceId: String,
    val customerId: String,
    val idempotencyKey: String,
)
