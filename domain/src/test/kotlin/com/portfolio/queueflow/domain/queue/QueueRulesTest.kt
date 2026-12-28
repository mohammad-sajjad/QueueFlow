package com.portfolio.queueflow.domain.queue
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: QueueRulesTest class.
 */
class QueueRulesTest {

    @Test
    fun etaUsesOnlyNonNegativeInputs() {
        assertEquals(24, etaMinutes(3, 8))
        assertEquals(0, etaMinutes(-1, 8))
        assertEquals(0, etaMinutes(3, -8))
    }

    @Test
    fun completedTokenCanNotTransit() {
        assertFalse(TokenStatus.COMPLETED.canTransitionTo(TokenStatus.CALLED))
    }

    @Test
    fun waitingTokenCanBeCalledButNotCompletedDirectly() {
        assertTrue(TokenStatus.WAITING.canTransitionTo(TokenStatus.CALLED))
        assertFalse(TokenStatus.WAITING.canTransitionTo(TokenStatus.COMPLETED))

    }

}
