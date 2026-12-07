package com.example.androidproject.ui.fleet

import androidx.lifecycle.ViewModel
import com.example.androidproject.data.Shuttle
import com.example.androidproject.data.ShuttleRepository
import com.example.androidproject.data.ShuttleStatus

data class FleetUiState(
    val shuttles: List<Shuttle> = emptyList(),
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
    val uiState: FleetUiState
        get() = FleetUiState(shuttles = repository.shuttles)

    fun onAddShuttle() = repository.addShuttle()

    fun onDeleteShuttle(id: Int) = repository.deleteShuttle(id)
}