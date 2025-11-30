package com.aakifa.weatherapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aakifa.weatherapp.data.WeatherRepository
import com.aakifa.weatherapp.data.remote.WeatherApi
import com.aakifa.weatherapp.data.remote.WeatherResponse
import java.net.UnknownHostException
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepository(WeatherApi.service)
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    var cityInput by mutableStateOf("")
        private set

    fun updateCityInput(value: String) {
        cityInput = value
    }

    fun fetchWeather() {
        val trimmedCity = cityInput.trim()
        if (trimmedCity.isEmpty()) {
            _uiState.value = WeatherUiState.Error("Please enter a city name.")
            return
        }

        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                val response = repository.getCurrentWeather(trimmedCity)
                val displayData = toDisplayData(response)
                _uiState.value = WeatherUiState.Success(displayData)
            } catch (error: UnknownHostException) {
                _uiState.value = WeatherUiState.Error("No internet connection. Please check your network.")
            } catch (error: HttpException) {
                val message = if (error.code() == 400) {
                    "City not found. Please try again."
                } else {
                    "Unable to fetch weather right now. Please try again."
                }
                _uiState.value = WeatherUiState.Error(message)
            } catch (error: Exception) {
                _uiState.value = WeatherUiState.Error("Something went wrong. Please try again.")
            }
        }
    }

    private fun toDisplayData(response: WeatherResponse): WeatherDisplayData {
        val tempC = response.current.tempC
        val feelsLikeC = response.current.feelsLikeC ?: tempC
        val humidity = response.current.humidity
        val windSpeed = response.current.windKph
        val chanceOfRain = response.current.cloud.coerceIn(0, 100)
        val condition = response.current.condition.text

        val outdoorScore = calculateOutdoorScore(
            temperature = tempC,
            humidity = humidity,
            windSpeed = windSpeed,
            chanceOfRain = chanceOfRain
        )

        val suggestion = buildSuggestion(
            outdoorScore = outdoorScore,
            condition = condition,
            temperature = tempC,
            chanceOfRain = chanceOfRain,
            windSpeed = windSpeed
        )

        return WeatherDisplayData(
            city = response.location.name,
            country = response.location.country,
            condition = condition,
            temperatureC = tempC,
            feelsLikeC = feelsLikeC,
            humidity = humidity,
            windSpeedKph = windSpeed,
            chanceOfRain = chanceOfRain,
            outdoorScore = outdoorScore,
            suggestion = suggestion,
            iconUrl = "https:${response.current.condition.icon}"
        )
    }

    private fun calculateOutdoorScore(
        temperature: Double,
        humidity: Int,
        windSpeed: Double,
        chanceOfRain: Int
    ): Int {
        val tempScore = when {
            temperature in 18.0..26.0 -> 100.0
            temperature < 18.0 -> (100 - (18.0 - temperature) * 6).coerceIn(0.0, 100.0)
            else -> (100 - (temperature - 26.0) * 6).coerceIn(0.0, 100.0)
        }

        val humidityScore = when {
            humidity in 30..60 -> 100.0
            humidity < 30 -> (100 - (30 - humidity) * 2.5).coerceIn(0.0, 100.0)
            else -> (100 - (humidity - 60) * 2.5).coerceIn(0.0, 100.0)
        }

        val windScore = when {
            windSpeed <= 10 -> 100.0
            windSpeed <= 20 -> 85.0
            windSpeed <= 30 -> 70.0
            else -> (100 - (windSpeed - 30) * 2.5).coerceAtLeast(30.0)
        }

        val rainScore = (100 - chanceOfRain).coerceIn(0, 100).toDouble()

        val weightedScore = (tempScore * 0.35) +
            (humidityScore * 0.25) +
            (windScore * 0.20) +
            (rainScore * 0.20)

        return weightedScore.roundToInt().coerceIn(0, 100)
    }

    private fun buildSuggestion(
        outdoorScore: Int,
        condition: String,
        temperature: Double,
        chanceOfRain: Int,
        windSpeed: Double
    ): String {
        val conditionLower = condition.lowercase()
        return when {
            chanceOfRain > 60 || "rain" in conditionLower -> "Rainy conditions ahead. Consider indoor plans or bring rain gear."
            outdoorScore >= 85 && temperature in 16.0..28.0 && "sun" in conditionLower ->
                "Great day for hiking or a picnic!"
            outdoorScore >= 80 -> "Lovely weather for cycling or exploring the outdoors."
            outdoorScore >= 65 && windSpeed < 20 -> "Perfect for a relaxed walk or outdoor coffee."
            outdoorScore >= 50 -> "Decent weather. Maybe plan a short outdoor break."
            "snow" in conditionLower -> "Chilly with snow. Bundle up if you head outside!"
            else -> "Conditions aren’t ideal. Indoor activities might be more comfortable."
        }
    }
}

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data class Success(val data: WeatherDisplayData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

data class WeatherDisplayData(
    val city: String,
    val country: String,
    val condition: String,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val humidity: Int,
    val windSpeedKph: Double,
    val chanceOfRain: Int,
    val outdoorScore: Int,
    val suggestion: String,
    val iconUrl: String
)

