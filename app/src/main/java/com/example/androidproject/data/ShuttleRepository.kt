package com.example.androidproject.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.androidproject.network.CurrentWeatherDto
import com.example.androidproject.network.SpaceWeatherApi
import com.example.androidproject.network.retryTransient

class ShuttleRepository(
    private val weatherApi: SpaceWeatherApi,
) {
    var shuttles by mutableStateOf(startShuttles())
        private set

    private var nextId: Int = (shuttles.maxOfOrNull { it.id } ?: 0) + 1

    fun shuttle(id: Int): Shuttle? = shuttles.find { it.id == id }

    suspend fun loadSpaceportWeather(spaceport: Spaceport): SpaceportWeather {
        val response = retryTransient {
            weatherApi.getSpaceportWeather(
                latitude = spaceport.latitude,
                longitude = spaceport.longitude,
            )
        }
        return response.current.toDomain(spaceport)
    }

    fun addShuttle() {
        val id = nextId++
        val spaceport = Spaceport.entries[(id - 1) % Spaceport.entries.size]
        val newShuttle = Shuttle(
            id = id,
            name = "Шаттл-$id",
            spaceport = spaceport,
        )
        shuttles = listOf(newShuttle) + shuttles
    }

    fun deleteShuttle(id: Int) {
        val target = shuttle(id) ?: return
        shuttles = shuttles - target
    }

    fun loadCargo(id: Int) = updateShuttle(id) { shuttle ->
        if (!shuttle.canLoadCargo) return@updateShuttle shuttle
        shuttle.copy(
            cargo = (shuttle.cargo + ShuttleRules.CARGO_STEP).coerceAtMost(ShuttleRules.MAX_CARGO),
        )
    }

    fun launch(id: Int, weather: SpaceportWeather? = null) = updateShuttle(id) { shuttle ->
        if (!shuttle.canLaunchWith(weather)) return@updateShuttle shuttle
        val fuelPenalty = weather?.extraLaunchFuelCost ?: 0
        shuttle.copy(
            fuel = (shuttle.fuel - fuelPenalty).coerceAtLeast(0),
            status = ShuttleStatus.IN_FLIGHT,
        )
    }

    fun jump(id: Int) = updateShuttle(id) { shuttle ->
        if (!shuttle.canJump) return@updateShuttle shuttle
        val newFuel = (shuttle.fuel - ShuttleRules.JUMP_FUEL_COST).coerceAtLeast(0)
        val newHull = (shuttle.hull - ShuttleRules.JUMP_HULL_DAMAGE).coerceAtLeast(0)
        val newStatus = if (newHull == 0) ShuttleStatus.CRITICAL_FAILURE else shuttle.status
        shuttle.copy(
            fuel = newFuel,
            hull = newHull,
            status = newStatus,
        )
    }

    fun dock(id: Int) = updateShuttle(id) { shuttle ->
        if (!shuttle.canDock) return@updateShuttle shuttle
        shuttle.copy(status = ShuttleStatus.DOCKED)
    }

    fun reset(id: Int) = updateShuttle(id) { shuttle ->
        Shuttle(
            id = shuttle.id,
            name = shuttle.name,
            spaceport = shuttle.spaceport,
        )
    }

    private fun updateShuttle(id: Int, transform: (Shuttle) -> Shuttle) {
        val current = shuttle(id) ?: return
        val updated = transform(current)
        if (updated == current) return
        shuttles = shuttles.map { if (it.id == id) updated else it }
    }
}

private fun CurrentWeatherDto.toDomain(spaceport: Spaceport): SpaceportWeather =
    SpaceportWeather(
        spaceport = spaceport,
        temperatureCelsius = temperatureCelsius,
        windSpeedKmh = windSpeedKmh,
        cloudCoverPercent = cloudCoverPercent,
    )