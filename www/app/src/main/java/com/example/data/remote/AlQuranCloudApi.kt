package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface AlQuranCloudApi {

    @GET("v1/page/{page}/quran-uthmani")
    suspend fun getUthmaniPage(@Path("page") page: Int): PageApiResponse

    @GET("v1/page/{page}/quran-tajweed")
    suspend fun getTajweedPage(@Path("page") page: Int): PageApiResponse

    @GET("v1/page/{page}/ar.muyassar")
    suspend fun getMuyassarPage(@Path("page") page: Int): PageApiResponse

    @GET("v1/ayah/{reference}/ar.muyassar")
    suspend fun getAyahTafsir(@Path("reference") reference: String): SingleAyahApiResponse

    @GET("v1/ayah/{reference}/quran-uthmani")
    suspend fun getSingleAyah(@Path("reference") reference: String): SingleAyahApiResponse

    @GET("v1/search/{keyword}/all/quran-simple-clean")
    suspend fun searchQuran(@Path("keyword") keyword: String): SearchApiResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/"

        fun create(): AlQuranCloudApi {
            val moshi = Moshi.Builder()
                .add(SajdaJsonAdapter())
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
                .create(AlQuranCloudApi::class.java)
        }
    }
}
