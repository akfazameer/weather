package com.aakifa.weatherapp.data.remote

import com.squareup.moshi.Json

data class WeatherResponse(
    val location: Location,
    val current: Current
)

data class Location(
    val name: String,
    val country: String,
    val region: String?,
    @Json(name = "tz_id")
    val timeZoneId: String?,
    val localtime: String?
)

data class Current(
    @Json(name = "temp_c")
    val tempC: Double,
    @Json(name = "feelslike_c")
    val feelsLikeC: Double?,
    val humidity: Int,
    @Json(name = "wind_kph")
    val windKph: Double,
    val cloud: Int,
    val condition: Condition,
    @Json(name = "precip_mm")
    val precipMm: Double,
    @Json(name = "is_day")
    val isDay: Int
)

data class Condition(
    val text: String,
    val icon: String
)

