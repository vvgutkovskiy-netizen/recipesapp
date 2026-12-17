package com.example.recipesapp.data.remote

import co.touchlab.kermit.Logger
import com.example.recipesapp.data.remote.dto.RefreshTokenRequestDto
import com.example.recipesapp.data.remote.dto.RefreshTokenResponseDto
import com.example.recipesapp.data.storage.TokenStorage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.logging.Logger as KtorLogger

private const val BASE_URL = "https://dummyjson.com/"

fun createHttpClient(tokenStorage: TokenStorage): HttpClient {
    val jsonConfig = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    return HttpClient(CIO) {
        install(ContentNegotiation) {
            json(jsonConfig)
        }

        install(Logging) {
            level = LogLevel.BODY
            logger = object : KtorLogger {
                override fun log(message: String) {
                    Logger.d("Ktor") { message }
                }
            }
        }

        defaultRequest {
            url(BASE_URL)
            contentType(ContentType.Application.Json)
        }

        install(Auth) {
            bearer {
                loadTokens {
                    val accessToken = tokenStorage.getAccessToken()
                    val refreshToken = tokenStorage.getRefreshToken()
                    if (!accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
                        BearerTokens(accessToken = accessToken, refreshToken = refreshToken)
                    } else {
                        null
                    }
                }

                refreshTokens {
                    val refreshToken = oldTokens?.refreshToken ?: tokenStorage.getRefreshToken()
                    if (refreshToken.isNullOrBlank()) {
                        tokenStorage.clearTokens()
                        return@refreshTokens null
                    }

                    try {
                        Logger.i("AuthRefresh") { "Access token expired, refreshing tokens..." }
                        val response = client.post("auth/refresh") {
                            markAsRefreshTokenRequest()
                            contentType(ContentType.Application.Json)
                            setBody(
                                RefreshTokenRequestDto(
                                    refreshToken = refreshToken,
                                    expiresInMins = 30
                                )
                            )
                        }

                        if (response.status.isSuccess()) {
                            val refreshed = response.body<RefreshTokenResponseDto>()
                            tokenStorage.saveTokens(
                                accessToken = refreshed.accessToken,
                                refreshToken = refreshed.refreshToken
                            )
                            Logger.i("AuthRefresh") { "Tokens refreshed and saved successfully" }
                            BearerTokens(
                                accessToken = refreshed.accessToken,
                                refreshToken = refreshed.refreshToken
                            )
                        } else {
                            Logger.w("AuthRefresh") { "Refresh failed with status ${response.status}" }
                            tokenStorage.clearTokens()
                            null
                        }
                    } catch (e: Exception) {
                        Logger.e("AuthRefresh", e) { "Error while refreshing tokens" }
                        null
                    }
                }

                sendWithoutRequest { request ->
                    val path = request.url.encodedPath
                    !path.endsWith("auth/login") && !path.endsWith("auth/refresh")
                }
            }
        }
    }
}