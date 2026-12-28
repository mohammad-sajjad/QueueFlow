package com.portfolio.queueflow.domain.queue

import kotlinx.coroutines.flow.Flow


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: QueueRepository class.
 */
interface QueueRepository {
    fun observeTokens(): Flow<List<Token>>
    fun observeEvents(): Flow<QueueEvent>
    fun observeOffline(): Flow<Boolean>

    // A repeated request returns the existing active token.
    suspend fun join(command: JoinQueueCommand): Token

    // Returns null when nobody is eligible or a token is already being served.
    suspend fun callNext(branchId: String, serviceId: String): Token?

    suspend fun transition(tokenId: String, targetStatus: TokenStatus): Token
    suspend fun setOffline(offline: Boolean)
}
