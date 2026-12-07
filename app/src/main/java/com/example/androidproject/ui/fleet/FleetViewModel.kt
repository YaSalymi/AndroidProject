package com.example.androidproject.ui.fleet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidproject.data.Shuttle
import com.example.androidproject.data.ShuttleRepository
import com.example.androidproject.data.ShuttleStatus
import com.example.androidproject.data.Spaceport
import com.example.androidproject.data.SpaceportWeather
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Content(val weather: SpaceportWeather) : WeatherUiState
    data class Error(
        val message: String,
        val canRetry: Boolean,
    ) : WeatherUiState
}

data class FleetUiState(
    val shuttles: List<Shuttle> = emptyList(),
    val hubWeatherState: WeatherUiState = WeatherUiState.Loading,
) {
    val totalCount: Int
        get() = shuttles.size

    val inFlightCount: Int
        get() = shuttles.count { it.status == ShuttleStatus.IN_FLIGHT }

    val criticalCount: Int
        get() = shuttles.count { it.isCritical }
}

class FleetViewModel(
    private val repository: ShuttleRepository,
) : ViewModel() {
    var hubWeatherState: WeatherUiState by mutableStateOf(WeatherUiState.Loading)
        private set

    private var weatherJob: Job? = null

    val uiState: FleetUiState
        get() = FleetUiState(
            shuttles = repository.shuttles,
            hubWeatherState = hubWeatherState,
        )

    init {
        loadHubWeather()
    }

    fun onRefreshWeather() {
        loadHubWeather()
    }

    fun onAddShuttle() = repository.addShuttle()

    fun onDeleteShuttle(id: Int) = repository.deleteShuttle(id)

    private fun loadHubWeather() {
        if (weatherJob?.isActive == true) return
        weatherJob = viewModelScope.launch {
            hubWeatherState = WeatherUiState.Loading
            hubWeatherState = fetchHubWeather()
        }
    }

    private suspend fun fetchHubWeather(): WeatherUiState = try {
        val weather = repository.loadSpaceportWeather(Spaceport.VOSTOCHNY)
        WeatherUiState.Content(weather)
    } catch (e: IOException) {
        WeatherUiState.Error(
            message = "Нет соединения с сервером метеоцентра",
            canRetry = true,
        )
    } catch (e: HttpException) {
        if (e.code() == 404) {
            WeatherUiState.Error(
                message = "Метеостанция не найдена (HTTP 404)",
                canRetry = false,
            )
        } else {
            WeatherUiState.Error(
                message = "Ошибка метеосервера (HTTP ${e.code()})",
                canRetry = e.code() >= 500,
            )
        }
    } catch (e: SerializationException) {
        WeatherUiState.Error(
            message = "Ошибка разбора метеоданных",
            canRetry = false,
        )
    }
}