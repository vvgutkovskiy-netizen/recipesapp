package com.example.recipesapp.data.remote

import com.example.recipesapp.data.remote.dto.ApiErrorDto
import com.example.recipesapp.data.remote.dto.RecipesPageResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

class RecipesApiException(
    message: String,
    val statusCode: Int? = null
) : Exception(message)

class RecipesApi(
    private val httpClient: HttpClient
) {
    suspend fun getRecipes(limit: Int, skip: Int): RecipesPageResponseDto {
        val response = httpClient.get("recipes") {
            parameter("limit", limit)
            parameter("skip", skip)
        }
        if (response.status.isSuccess()) {
            return response.body()
        } else {
            val serverMessage = runCatching { response.body<ApiErrorDto>().message }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
            throw RecipesApiException(
                message = serverMessage ?: "HTTP ${response.status.value}",
                statusCode = response.status.value
            )
        }
    }
}