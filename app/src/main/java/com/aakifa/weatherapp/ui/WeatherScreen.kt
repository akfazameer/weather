package com.aakifa.weatherapp.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aakifa.weatherapp.R

@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = stringResource(id = R.string.app_title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Plan your perfect outdoor activities with live weather insights.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                CityInputSection(
                    city = viewModel.cityInput,
                    onCityChange = viewModel::updateCityInput,
                    onSearchClicked = viewModel::fetchWeather,
                    isLoading = uiState is WeatherUiState.Loading
                )
                Spacer(modifier = Modifier.height(24.dp))
                Crossfade(targetState = uiState, label = "weather_state") { state ->
                    when (state) {
                        is WeatherUiState.Idle -> {
                            PlaceholderMessage(
                                message = "Enter a city to see how outdoor-friendly the weather is today."
                            )
                        }

                        is WeatherUiState.Loading -> {
                            LoadingSection()
                        }

                        is WeatherUiState.Error -> {
                            ErrorCard(message = state.message)
                        }

                        is WeatherUiState.Success -> {
                            WeatherDetails(data = state.data)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CityInputSection(
    city: String,
    onCityChange: (String) -> Unit,
    onSearchClicked: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = city,
            onValueChange = onCityChange,
            modifier = Modifier.fillMaxWidth(),
            supportingText = {
                Text("Tip: Try adding the country for more precise results, e.g., \"Paris, France\".")
            },
            singleLine = true,
            placeholder = {
                Text("Search by city name")
            }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onSearchClicked,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text(text = if (isLoading) "Checking weather..." else "Get weather")
        }
    }
}

@Composable
private fun LoadingSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Fetching the latest outdoor insights...",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Whoops!",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun PlaceholderMessage(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun WeatherDetails(data: WeatherDisplayData) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OverviewCard(data)
        OutdoorScoreCard(data)
        SuggestionCard(data.suggestion)
    }
}

@Composable
private fun OverviewCard(data: WeatherDisplayData) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${data.city}, ${data.country}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = data.condition,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Divider()
            WeatherStatRow(
                label = "Temperature",
                value = "${data.temperatureC.toInt()}°C (feels like ${data.feelsLikeC.toInt()}°C)"
            )
            WeatherStatRow(
                label = "Humidity",
                value = "${data.humidity}%"
            )
            WeatherStatRow(
                label = "Wind speed",
                value = "${data.windSpeedKph} km/h"
            )
            WeatherStatRow(
                label = "Chance of rain",
                value = "${data.chanceOfRain}%"
            )
        }
    }
}

@Composable
private fun WeatherStatRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun OutdoorScoreCard(data: WeatherDisplayData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Outdoor friendliness",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${data.outdoorScore}%",
                style = MaterialTheme.typography.displaySmall
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                shape = MaterialTheme.shapes.small
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(fraction = (data.outdoorScore.coerceIn(0, 100) / 100f).coerceIn(0f, 1f)),
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.small
                ) {}
            }
            Text(
                text = "Score reflects ideal temperature, comfortable humidity, mild winds, and low rain risk.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SuggestionCard(suggestion: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Outdoor activity ideas",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = suggestion,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

