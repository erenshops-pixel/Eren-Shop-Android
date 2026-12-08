
package com.erenshop.app.network

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    // Login with existing Website account
    @POST("auth/login")
    suspend fun login(
        @Body body: JsonObject
    ): Response<JsonObject>

    // Register a new Website account
    @POST("auth/register")
    suspend fun register(
        @Body body: JsonObject
    ): Response<JsonObject>

    // Get logged-in account information
    @GET("api/me")
    suspend fun getMyProfile(): Response<JsonObject>

    // Get all available games
    @GET("api/catalog/games")
    suspend fun getGames(): Response<JsonObject>

    // Get products for a selected game
    @GET("api/catalog/products")
    suspend fun getProducts(
        @Query("game") gameKey: String
    ): Response<JsonObject>

    // Get payment methods
    @GET("api/payment-info")
    suspend fun getPaymentInfo(): Response<JsonObject>

    // Get account notifications
    @GET("api/notifications")
    suspend fun getNotifications(): Response<JsonObject>

    // Mark a notification as read
    @POST("api/notifications/read")
    suspend fun markNotificationRead(
        @Body body: JsonObject
    ): Response<JsonObject>
}
