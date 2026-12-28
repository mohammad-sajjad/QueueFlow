package com.portfolio.queueflow.domain.queue


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: QueueRules class.
 */

enum class TokenStatus {
    WAITING, CHECKED_IN, CALLED, SERVING, SKIPPED, COMPLETED, CANCELLED

}

val TokenStatus.isActive: Boolean
    get() = this != TokenStatus.COMPLETED && this != TokenStatus.CANCELLED

fun etaMinutes(peopleAhead: Int, averageMinutes: Int): Int = peopleAhead.coerceAtLeast(0) * averageMinutes.coerceAtLeast(0)


fun TokenStatus.canTransitionTo(next: TokenStatus): Boolean = when (this) {
    TokenStatus.WAITING ->
        next in setOf(TokenStatus.CHECKED_IN, TokenStatus.CALLED, TokenStatus.CANCELLED,
            TokenStatus.SKIPPED
        )

    TokenStatus.CHECKED_IN ->
        next in setOf(TokenStatus.CALLED, TokenStatus.CANCELLED, TokenStatus.SKIPPED)

    TokenStatus.CALLED ->
        next in setOf(TokenStatus.CALLED, TokenStatus.SERVING, TokenStatus.SKIPPED)

    TokenStatus.SERVING -> next == TokenStatus.COMPLETED
    TokenStatus.SKIPPED -> next == TokenStatus.WAITING
    TokenStatus.COMPLETED, TokenStatus.CANCELLED -> false
}
