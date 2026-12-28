package com.portfolio.queueflow.domain.auth

data class AuthSession(val userId: String, val email: String)

sealed interface SignInResult {
    data class Success(val session: AuthSession) : SignInResult
    data object InvalidCredentials : SignInResult
}

interface AuthRepository {
    suspend fun signIn(email: String, password: String): SignInResult
}
