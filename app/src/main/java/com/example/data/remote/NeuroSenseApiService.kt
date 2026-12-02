package com.example.data.remote

import com.example.data.local.SessionManager
import com.example.data.model.BrainAssessmentResponse
import com.example.data.model.ChangePasswordRequest
import com.example.data.model.HistoryItem
import com.example.data.model.LoginRequest
import com.example.data.model.LogoutRequest
import com.example.data.model.MessageResponse
import com.example.data.model.NearbySpecialistsRequest
import com.example.data.model.PasswordResetConfirmRequest
import com.example.data.model.PasswordResetRequest
import com.example.data.model.QuizAssessmentResponse
import com.example.data.model.QuizSubmissionRequest
import com.example.data.model.RegisterRequest
import com.example.data.model.RegisterResponse
import com.example.data.model.SpecialistPlace
import com.example.data.model.SpiralAssessmentResponse
import com.example.data.model.TokenPairResponse
import com.example.data.model.TokenRefreshRequest
import com.example.data.model.TokenRefreshResponse
import com.example.data.model.UnifiedRiskScoreResponse
import com.example.data.model.UserProfile
import com.example.data.model.VoiceAssessmentResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import java.util.concurrent.TimeUnit

interface NeuroSenseApiService {

    @POST("register/")
    suspend fun register(@Body body: RegisterRequest): retrofit2.Response<RegisterResponse>

    @POST("token/")
    suspend fun login(@Body body: LoginRequest): retrofit2.Response<TokenPairResponse>

    @POST("token/refresh/")
    fun refreshTokenSync(@Body body: TokenRefreshRequest): Call<TokenRefreshResponse>

    @POST("logout/")
    suspend fun logout(@Body body: LogoutRequest): retrofit2.Response<Unit>

    @GET("profile/")
    suspend fun getProfile(): retrofit2.Response<UserProfile>

    @PUT("profile/password/")
    suspend fun changePassword(@Body body: ChangePasswordRequest): retrofit2.Response<MessageResponse>

    @POST("password-reset/")
    suspend fun requestPasswordReset(@Body body: PasswordResetRequest): retrofit2.Response<MessageResponse>

    @POST("password-reset-confirm/")
    suspend fun confirmPasswordReset(@Body body: PasswordResetConfirmRequest): retrofit2.Response<MessageResponse>

    @POST("assessments/quiz/")
    suspend fun submitQuiz(@Body body: QuizSubmissionRequest): retrofit2.Response<QuizAssessmentResponse>

    @Multipart
    @POST("assessments/spiral/")
    suspend fun submitSpiral(@Part image: MultipartBody.Part): retrofit2.Response<SpiralAssessmentResponse>

    @Multipart
    @POST("assessments/voice/")
    suspend fun submitVoice(@Part audio: MultipartBody.Part): retrofit2.Response<VoiceAssessmentResponse>

    @Multipart
    @POST("assessments/brain/")
    suspend fun submitBrain(@Part image: MultipartBody.Part): retrofit2.Response<BrainAssessmentResponse>

    @GET("history/")
    suspend fun getHistory(): retrofit2.Response<List<HistoryItem>>

    @GET("risk-score/")
    suspend fun getRiskScore(): retrofit2.Response<UnifiedRiskScoreResponse>

    @POST("nearby-specialists/")
    suspend fun getNearbySpecialists(@Body body: NearbySpecialistsRequest): retrofit2.Response<List<SpecialistPlace>>
}

class NeuroSenseApiClient(
    private val sessionManager: SessionManager,
    private val onAuthExpired: () -> Unit
) {
    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var currentBaseUrl: String = ""

    @Volatile
    private var cachedService: NeuroSenseApiService? = null

    fun getService(): NeuroSenseApiService {
        val targetBaseUrl = sessionManager.cachedBaseUrl.ifBlank { SessionManager.DEFAULT_BASE_URL }
        val existing = cachedService
        if (existing != null && currentBaseUrl == targetBaseUrl) {
            return existing
        }
        synchronized(this) {
            if (cachedService != null && currentBaseUrl == targetBaseUrl) {
                return cachedService!!
            }
            val service = buildRetrofit(targetBaseUrl).create(NeuroSenseApiService::class.java)
            currentBaseUrl = targetBaseUrl
            cachedService = service
            return service
        }
    }

    private fun buildRetrofit(baseUrl: String): Retrofit {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val path = original.url.encodedPath
            val isPublicAuthEndpoint = path.endsWith("/token/") ||
                path.endsWith("/token/refresh/") ||
                path.endsWith("/register/") ||
                path.endsWith("/password-reset/") ||
                path.endsWith("/password-reset-confirm/")

            val token = sessionManager.cachedAccessToken
            val requestBuilder = original.newBuilder()
            if (!isPublicAuthEndpoint && !token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
            chain.proceed(requestBuilder.build())
        }

        val tokenAuthenticator = object : Authenticator {
            override fun authenticate(route: Route?, response: Response): Request? {
                if (responseCount(response) >= 2) {
                    return null
                }
                val path = response.request.url.encodedPath
                if (path.endsWith("/token/") || path.endsWith("/token/refresh/")) {
                    return null
                }
                val refresh = sessionManager.cachedRefreshToken ?: run {
                    onAuthExpired()
                    return null
                }

                return try {
                    val refreshRetrofit = Retrofit.Builder()
                        .baseUrl(baseUrl)
                        .addConverterFactory(MoshiConverterFactory.create(moshi))
                        .build()
                    val refreshApi = refreshRetrofit.create(NeuroSenseApiService::class.java)
                    val refreshResponse = refreshApi.refreshTokenSync(TokenRefreshRequest(refresh)).execute()
                    if (refreshResponse.isSuccessful && refreshResponse.body() != null) {
                        val newAccess = refreshResponse.body()!!.access
                        runBlocking {
                            sessionManager.updateAccessToken(newAccess)
                        }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccess")
                            .build()
                    } else {
                        runBlocking { sessionManager.clearSession() }
                        onAuthExpired()
                        null
                    }
                } catch (e: Exception) {
                    null
                }
            }

            private fun responseCount(response: Response): Int {
                var result = 1
                var prior = response.priorResponse
                while (prior != null) {
                    result++
                    prior = prior.priorResponse
                }
                return result
            }
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(logging)
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }
}
