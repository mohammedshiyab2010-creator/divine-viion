package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OkSurfNewsItem(
    val title: String,
    val link: String,
    val source: String,
    val source_logo: String? = null,
    val og: String? = null
)

@JsonClass(generateAdapter = true)
data class OkSurfNewsResponse(
    val US: List<OkSurfNewsItem>? = null,
    val World: List<OkSurfNewsItem>? = null,
    val Business: List<OkSurfNewsItem>? = null,
    val Technology: List<OkSurfNewsItem>? = null,
    val Entertainment: List<OkSurfNewsItem>? = null,
    val Science: List<OkSurfNewsItem>? = null,
    val Health: List<OkSurfNewsItem>? = null,
    val Sports: List<OkSurfNewsItem>? = null
)

@JsonClass(generateAdapter = true)
data class JikanImageUrls(
    val image_url: String? = null,
    val small_image_url: String? = null,
    val large_image_url: String? = null
)

@JsonClass(generateAdapter = true)
data class JikanImages(
    val jpg: JikanImageUrls? = null,
    val webp: JikanImageUrls? = null
)

@JsonClass(generateAdapter = true)
data class JikanAnime(
    val mal_id: Int,
    val title: String,
    val images: JikanImages? = null,
    val synopsis: String? = null,
    val score: Float? = null,
    val episodes: Int? = null,
    val status: String? = null,
    val type: String? = null
)

@JsonClass(generateAdapter = true)
data class JikanSeasonResponse(
    val data: List<JikanAnime>? = null
)

interface OkSurfNewsApi {
    @GET("api/v1/cors/news-feed")
    suspend fun getNewsFeed(): OkSurfNewsResponse
}

interface JikanNewsApi {
    @GET("seasons/now")
    suspend fun getCurrentSeasonAnime(): JikanSeasonResponse

    @GET("schedules")
    suspend fun getAnimeSchedule(
        @Query("filter") dayOfWeek: String? = null,
        @Query("limit") limit: Int = 20
    ): JikanSeasonResponse

    @GET("anime")
    suspend fun searchAnime(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): JikanSeasonResponse

    @GET("top/anime")
    suspend fun getTopAnime(
        @Query("limit") limit: Int = 20
    ): JikanSeasonResponse
}

object NewsClient {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okSurfRetrofit = Retrofit.Builder()
        .baseUrl("https://ok.surf/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val jikanRetrofit = Retrofit.Builder()
        .baseUrl("https://api.jikan.moe/v4/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val okSurfApi: OkSurfNewsApi = okSurfRetrofit.create(OkSurfNewsApi::class.java)
    val jikanApi: JikanNewsApi = jikanRetrofit.create(JikanNewsApi::class.java)
}
