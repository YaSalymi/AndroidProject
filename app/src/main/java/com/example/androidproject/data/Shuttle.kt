package com.example.androidproject.data

enum class ShuttleStatus(val label: String) {
    DOCKED("В доке базы"),
    IN_FLIGHT("В полёте"),
    CRITICAL_FAILURE("Авария систем"),
}

object ShuttleRules {
    const val MAX_FUEL = 100
    const val MAX_HULL = 100
    const val MAX_CARGO = 50
    const val CARGO_STEP = 10
    const val MIN_LAUNCH_FUEL = 30
    const val MIN_LAUNCH_HULL = 50
    const val JUMP_FUEL_COST = 25
    const val JUMP_HULL_DAMAGE = 35
    const val LOW_HULL_THRESHOLD = 30
}

data class Shuttle(
    val id: Int,
    val name: String,
    val fuel: Int = ShuttleRules.MAX_FUEL,
    val hull: Int = ShuttleRules.MAX_HULL,
    val cargo: Int = 0,
    val status: ShuttleStatus = ShuttleStatus.DOCKED,
) {
    init {
        require(fuel in 0..ShuttleRules.MAX_FUEL) {
            "Топливо должно быть в диапазоне 0..${ShuttleRules.MAX_FUEL}"
        }
        require(hull in 0..ShuttleRules.MAX_HULL) {
            "Целостность корпуса должна быть в диапазоне 0..${ShuttleRules.MAX_HULL}"
        }
        require(cargo in 0..ShuttleRules.MAX_CARGO) {
            "Загрузка трюма должна быть в диапазоне 0..${ShuttleRules.MAX_CARGO}"
        }
    }

    val isCritical: Boolean
        get() = status == ShuttleStatus.CRITICAL_FAILURE

    val canLoadCargo: Boolean
        get() = status == ShuttleStatus.DOCKED && cargo < ShuttleRules.MAX_CARGO

    val canLaunch: Boolean
        get() = status == ShuttleStatus.DOCKED &&
                fuel >= ShuttleRules.MIN_LAUNCH_FUEL &&
                hull >= ShuttleRules.MIN_LAUNCH_HULL

    val needsMaintenance: Boolean
        get() = status == ShuttleStatus.DOCKED && !canLaunch

    val canJump: Boolean
        get() = status == ShuttleStatus.IN_FLIGHT && fuel >= ShuttleRules.JUMP_FUEL_COST

    val canDock: Boolean
        get() = status == ShuttleStatus.IN_FLIGHT

    val isOneJumpFromFailure: Boolean
        get() = canJump && hull <= ShuttleRules.JUMP_HULL_DAMAGE
}

fun startShuttles(): List<Shuttle> = listOf(
    Shuttle(id = 1, name = "Шаттл-1 «Орион»"),
    Shuttle(id = 2, name = "Шаттл-2 «Атлас»", fuel = 75, hull = 65, cargo = 30, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 3, name = "Шаттл-3 «Вега»", fuel = 25, hull = 0, cargo = 40, status = ShuttleStatus.CRITICAL_FAILURE),
    Shuttle(id = 4, name = "Шаттл-4 «Борей»", fuel = 100, hull = 100, cargo = 50, status = ShuttleStatus.DOCKED),
    Shuttle(id = 5, name = "Шаттл-5 «Антарес»", fuel = 20, hull = 80, cargo = 10, status = ShuttleStatus.DOCKED),
    Shuttle(id = 6, name = "Шаттл-6 «Сириус»", fuel = 50, hull = 30, cargo = 20, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 7, name = "Шаттл-7 «Кастор»", fuel = 100, hull = 40, cargo = 0, status = ShuttleStatus.DOCKED),
    Shuttle(id = 8, name = "Шаттл-8 «Альтаир»", fuel = 100, hull = 100, cargo = 20, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 9, name = "Шаттл-9 «Ригель»", fuel = 0, hull = 0, cargo = 50, status = ShuttleStatus.CRITICAL_FAILURE),
    Shuttle(id = 10, name = "Шаттл-10 «Денеб»", fuel = 85, hull = 90, cargo = 0, status = ShuttleStatus.DOCKED),
    Shuttle(id = 11, name = "Шаттл-11 «Процион»", fuel = 15, hull = 65, cargo = 30, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 12, name = "Шаттл-12 «Полярный»"),
)