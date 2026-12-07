package com.example.androidproject.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class ShuttleRepository {
    var shuttles by mutableStateOf(startShuttles())
        private set

    private var nextId: Int = (shuttles.maxOfOrNull { it.id } ?: 0) + 1

    fun shuttle(id: Int): Shuttle? = shuttles.find { it.id == id }

    fun addShuttle() {
        val id = nextId++
        val newShuttle = Shuttle(id = id, name = "Шаттл-$id")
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

    fun launch(id: Int) = updateShuttle(id) { shuttle ->
        if (!shuttle.canLaunch) return@updateShuttle shuttle
        shuttle.copy(status = ShuttleStatus.IN_FLIGHT)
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
        Shuttle(id = shuttle.id, name = shuttle.name)
    }

    private fun updateShuttle(id: Int, transform: (Shuttle) -> Shuttle) {
        val current = shuttle(id) ?: return
        val updated = transform(current)
        if (updated == current) return
        shuttles = shuttles.map { if (it.id == id) updated else it }
    }
}