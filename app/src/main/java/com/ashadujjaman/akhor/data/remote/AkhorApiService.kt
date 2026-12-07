package com.ashadujjaman.akhor.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AkhorApiService {
    @POST("api/auth/session")
    suspend fun initSession(@Body body: SessionInitRequest): SessionInitResponse

    @POST("api/auth/qr/verify")
    suspend fun verifyWebQrLogin(@Body body: QrVerifyRequestDto): QrVerifyResponseDto

    @GET("api/auth/devices")
    suspend fun getDevices(): DeviceListResponseDto

    @DELETE("api/auth/devices/{deviceId}")
    suspend fun removeDevice(
        @Path("deviceId") deviceId: String,
        @Query("pin") pin: String? = null,
    ): RemoveDeviceResponseDto

    @POST("api/sync/push")
    suspend fun pushSync(@Body body: SyncPushRequest): SyncPushResponse

    @GET("api/sync/pull")
    suspend fun pullSync(@Query("since") since: Long): SyncPullResponse

    @PUT("api/preferences")
    suspend fun updatePreferences(@Body body: RemotePreferencesDto): PreferencesResponse

    @Multipart
    @POST("api/media/upload")
    suspend fun uploadMedia(
        @Part file: MultipartBody.Part,
        @Part("id") id: RequestBody,
        @Part("bookId") bookId: RequestBody?,
        @Part("chapterId") chapterId: RequestBody?,
        @Part("fileName") fileName: RequestBody,
        @Part("createdAt") createdAt: RequestBody,
    ): MediaAssetResponse

    @DELETE("api/media/{id}")
    suspend fun deleteMedia(@Path("id") assetId: String): MediaAssetResponse
}
