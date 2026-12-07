package com.example.androidproject.ui.shuttle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidproject.data.Shuttle
import com.example.androidproject.data.ShuttleRepository
import com.example.androidproject.data.SpaceportWeather
import com.example.androidproject.ui.fleet.WeatherUiState
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

data class ShuttleUiState(
    val shuttle: Shuttle? = null,
    val weatherState: WeatherUiState = WeatherUiState.Loading,
) {
    val loadedWeather: SpaceportWeather?
        get() = (weatherState as? WeatherUiState.Content)?.weather
}

class ShuttleViewModel(
    private val shuttleId: Int,
    private val repository: ShuttleRepository,
) : ViewModel() {
    var weatherState: WeatherUiState by mutableStateOf(WeatherUiState.Loading)
        private set

    private var weatherJob: Job? = null

    val uiState: ShuttleUiState
        get() = ShuttleUiState(
            shuttle = repository.shuttle(shuttleId),
            weatherState = weatherState,
        )

    init {
        loadWeather()
    }

    fun onRetryWeather() {
        loadWeather()
    }

    fun onLoadCargo() = repository.loadCargo(shuttleId)

    fun onLaunch() = repository.launch(shuttleId, uiState.loadedWeather)

    fun onJump() = repository.jump(shuttleId)

    fun onDock() = repository.dock(shuttleId)

    fun onReset() = repository.reset(shuttleId)

    fun onDelete() = repository.deleteShuttle(shuttleId)

    private fun loadWeather() {
        val shuttle = repository.shuttle(shuttleId) ?: return
        if (weatherJob?.isActive == true) return
        weatherJob = viewModelScope.launch {
            weatherState = WeatherUiState.Loading
            weatherState = fetchWeather(shuttle)
        }
    }

    private suspend fun fetchWeather(shuttle: Shuttle): WeatherUiState = try {
        val weather = repository.loadSpaceportWeather(shuttle.spaceport)
        WeatherUiState.Content(weather)
    } catch (e: IOException) {
        WeatherUiState.Error(
            message = "Нет сети: не удалось получить метеосводку космодрома «${shuttle.spaceport.title}».",
            canRetry = true,
        )
    } catch (e: HttpException) {
        if (e.code() == 404) {
            WeatherUiState.Error(
                message = "Метеостанция не найдена (HTTP 404).",
                canRetry = false,
            )
        } else {
            WeatherUiState.Error(
                message = "Сбой сервера погоды (HTTP ${e.code()}).",
                canRetry = e.code() >= 500,
            )
        }
    } catch (e: SerializationException) {
        WeatherUiState.Error(
            message = "Получен некорректный ответ от сервера.",
            canRetry = false,
        )
    }
}