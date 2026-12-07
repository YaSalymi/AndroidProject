package com.example.androidproject.ui.shuttle

import androidx.lifecycle.ViewModel
import com.example.androidproject.data.Shuttle
import com.example.androidproject.data.ShuttleRepository

data class ShuttleUiState(
    val shuttle: Shuttle? = null,
)

class ShuttleViewModel(
    private val shuttleId: Int,
    private val repository: ShuttleRepository,
) : ViewModel() {
    val uiState: ShuttleUiState
        get() = ShuttleUiState(shuttle = repository.shuttle(shuttleId))

    fun onLoadCargo() = repository.loadCargo(shuttleId)

    fun onLaunch() = repository.launch(shuttleId)

    fun onJump() = repository.jump(shuttleId)

    fun onDock() = repository.dock(shuttleId)

    fun onReset() = repository.reset(shuttleId)

    fun onDelete() = repository.deleteShuttle(shuttleId)
}