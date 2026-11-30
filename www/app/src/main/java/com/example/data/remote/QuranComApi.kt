package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class QuranComPageResponse(
    val verses: List<QuranComVerseDto> = emptyList(),
    val pagination: QuranComPaginationDto? = null
)

@JsonClass(generateAdapter = true)
data class QuranComPaginationDto(
    @Json(name = "per_page") val perPage: Int = 50,
    @Json(name = "current_page") val currentPage: Int = 1,
    @Json(name = "next_page") val nextPage: Int? = null,
    @Json(name = "total_pages") val totalPages: Int = 1
)

@JsonClass(generateAdapter = true)
data class QuranComVerseDto(
    val id: Int,
    @Json(name = "verse_number") val verseNumber: Int,
    @Json(name = "verse_key") val verseKey: String,
    @Json(name = "juz_number") val juzNumber: Int = 1,
    @Json(name = "hizb_number") val hizbNumber: Int = 1,
    @Json(name = "page_number") val pageNumber: Int = 1,
    @Json(name = "text_uthmani") val textUthmani: String? = null,
    val words: List<QuranComWordDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class QuranComWordDto(
    val id: Long = 0L,
    val position: Int = 0,
    @Json(name = "char_type_name") val charTypeName: String = "word",
    @Json(name = "text_uthmani") val textUthmani: String? = null,
    val text: String? = null,
    @Json(name = "line_number") val lineNumber: Int = 1,
    @Json(name = "page_number") val pageNumber: Int = 1
)

interface QuranComApi {

    @GET("api/v4/verses/by_page/{page}")
    suspend fun getVersesByPage(
        @Path("page") page: Int,
        @Query("words") words: Boolean = true,
        @Query("fields") fields: String = "text_uthmani,juz_number,hizb_number,page_number,verse_key",
        @Query("word_fields") wordFields: String = "text_uthmani,line_number,char_type_name,page_number,position",
        @Query("mushaf") mushaf: Int = 1,
        @Query("per_page") perPage: Int = 50,
        @Query("page") paginationPage: Int = 1
    ): QuranComPageResponse

    companion object {
        private const val BASE_URL = "https://api.quran.com/"

        fun create(): QuranComApi {
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(QuranComApi::class.java)
        }
    }
}
