package com.portfolio.queueflow.data.auth

import com.portfolio.queueflow.domain.auth.AuthRepository
import com.portfolio.queueflow.domain.auth.AuthSession
import com.portfolio.queueflow.domain.auth.SignInResult
import javax.inject.Inject

class DemoAuthRepository @Inject constructor() : AuthRepository {
    override suspend fun signIn(email: String, password: String): SignInResult =
        if (email.trim().equals(DEMO_EMAIL, ignoreCase = true) && password == DEMO_PASSWORD) {
            SignInResult.Success(AuthSession(userId = "demo-user", email = DEMO_EMAIL))
        } else {
            SignInResult.InvalidCredentials
        }

    companion object {
        const val DEMO_EMAIL = "demo@queueflow.app"
        const val DEMO_PASSWORD = "demo1234"
    }
}
