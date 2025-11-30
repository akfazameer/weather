package com.aakifa.weatherapp.data

import com.aakifa.weatherapp.data.remote.WeatherApiService
import com.aakifa.weatherapp.data.remote.WeatherResponse

class WeatherRepository(
    private val apiService: WeatherApiService
) {

    suspend fun getCurrentWeather(cityName: String): WeatherResponse {
        return apiService.getCurrentWeather(API_KEY, cityName)
    }

    companion object {
        private const val API_KEY = "56e53ac4241a47c49e0122737251111"
    }
}

