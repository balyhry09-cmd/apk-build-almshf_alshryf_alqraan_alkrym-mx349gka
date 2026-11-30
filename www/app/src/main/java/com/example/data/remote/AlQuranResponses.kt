package com.example.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.ToJson

/**
 * Handles AlQuran Cloud `sajda` field which can be either `false` (boolean)
 * or a JSON object `{ "id": 1, "recommended": true, "obligatory": false }`.
 */
class SajdaJsonAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): Boolean {
        return when (reader.peek()) {
            JsonReader.Token.BOOLEAN -> reader.nextBoolean()
            JsonReader.Token.BEGIN_OBJECT -> {
                reader.skipValue()
                true
            }
            JsonReader.Token.NULL -> {
                reader.nextNull<Any>()
                false
            }
            else -> {
                reader.skipValue()
                false
            }
        }
    }

    @ToJson
    fun toJson(value: Boolean): Boolean = value
}

@JsonClass(generateAdapter = true)
data class PageApiResponse(
    val code: Int,
    val status: String,
    val data: PageApiData
)

@JsonClass(generateAdapter = true)
data class PageApiData(
    val number: Int,
    val ayahs: List<AyahApiDto>
)

@JsonClass(generateAdapter = true)
data class AyahApiDto(
    val number: Int,
    val text: String,
    val surah: SurahApiDto,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
    val hizbQuarter: Int,
    val sajda: Boolean = false
)

@JsonClass(generateAdapter = true)
data class SurahApiDto(
    val number: Int,
    val name: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@JsonClass(generateAdapter = true)
data class SingleAyahApiResponse(
    val code: Int,
    val status: String,
    val data: AyahApiDto
)

@JsonClass(generateAdapter = true)
data class SearchApiResponse(
    val code: Int,
    val status: String,
    val data: SearchApiData
)

@JsonClass(generateAdapter = true)
data class SearchApiData(
    val count: Int = 0,
    val matches: List<SearchMatchDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SearchMatchDto(
    val number: Int,
    val text: String,
    val surah: SearchSurahDto,
    val numberInSurah: Int,
    @Json(name = "page") val page: Int? = null
)

@JsonClass(generateAdapter = true)
data class SearchSurahDto(
    val number: Int,
    val name: String
)
