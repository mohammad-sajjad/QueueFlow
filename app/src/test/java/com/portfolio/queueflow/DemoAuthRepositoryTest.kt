package com.portfolio.queueflow

import com.portfolio.queueflow.data.auth.DemoAuthRepository
import com.portfolio.queueflow.domain.auth.SignInResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoAuthRepositoryTest {
    @Test fun acceptsOnlyDemoCredentials() = runBlocking {
        val repository = DemoAuthRepository()
        assertTrue(repository.signIn(" DEMO@QUEUEFLOW.APP ", "demo1234") is SignInResult.Success)
        assertEquals(SignInResult.InvalidCredentials, repository.signIn("demo@queueflow.app", "wrong"))
        assertEquals(SignInResult.InvalidCredentials, repository.signIn("other@example.com", "demo1234"))
    }
}
