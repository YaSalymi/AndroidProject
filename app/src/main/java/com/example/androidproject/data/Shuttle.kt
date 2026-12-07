package com.example.androidproject.data

enum class ShuttleStatus(val label: String) {
    DOCKED("В доке базы"),
    IN_FLIGHT("В полёте"),
    CRITICAL_FAILURE("Авария систем"),
}

enum class Spaceport(
    val title: String,
    val latitude: Double,
    val longitude: Double,
) {
    VOSTOCHNY("Восточный", 51.8844, 128.3340),
    BAIKONUR("Байконур", 45.9646, 63.3052),
    CAPE_CANAVERAL("Мыс Канаверал", 28.3922, -80.6077),
    KOUROU("Куру", 5.2360, -52.7686),
    TANEGASHIMA("Танэгасима", 30.4009, 130.9777),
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

    const val MAX_SAFE_WIND_KMH = 35.0
    const val GUSTY_WIND_KMH = 20.0
    const val HEAVY_CLOUD_PERCENT = 70
    const val ADVERSE_WEATHER_FUEL_PENALTY = 5
}

data class SpaceportWeather(
    val spaceport: Spaceport,
    val temperatureCelsius: Double,
    val windSpeedKmh: Double,
    val cloudCoverPercent: Int,
) {
    val isLaunchAllowed: Boolean
        get() = windSpeedKmh <= ShuttleRules.MAX_SAFE_WIND_KMH

    val isAdverseWeather: Boolean
        get() = windSpeedKmh > ShuttleRules.GUSTY_WIND_KMH ||
                cloudCoverPercent > ShuttleRules.HEAVY_CLOUD_PERCENT

    val extraLaunchFuelCost: Int
        get() = if (isLaunchAllowed && isAdverseWeather) {
            ShuttleRules.ADVERSE_WEATHER_FUEL_PENALTY
        } else {
            0
        }
}

data class Shuttle(
    val id: Int,
    val name: String,
    val spaceport: Spaceport = Spaceport.VOSTOCHNY,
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

    fun requiredLaunchFuel(weather: SpaceportWeather?): Int =
        ShuttleRules.MIN_LAUNCH_FUEL + (weather?.extraLaunchFuelCost ?: 0)

    fun canLaunchWith(weather: SpaceportWeather?): Boolean {
        if (status != ShuttleStatus.DOCKED) return false
        if (weather != null && !weather.isLaunchAllowed) return false
        return fuel >= requiredLaunchFuel(weather) && hull >= ShuttleRules.MIN_LAUNCH_HULL
    }

    val canJump: Boolean
        get() = status == ShuttleStatus.IN_FLIGHT && fuel >= ShuttleRules.JUMP_FUEL_COST

    val canDock: Boolean
        get() = status == ShuttleStatus.IN_FLIGHT

    val isOneJumpFromFailure: Boolean
        get() = canJump && hull <= ShuttleRules.JUMP_HULL_DAMAGE
}

fun startShuttles(): List<Shuttle> = listOf(
    Shuttle(id = 1, name = "Шаттл-1 «Орион»", spaceport = Spaceport.VOSTOCHNY),
    Shuttle(id = 2, name = "Шаттл-2 «Атлас»", spaceport = Spaceport.BAIKONUR, fuel = 75, hull = 65, cargo = 30, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 3, name = "Шаттл-3 «Вега»", spaceport = Spaceport.CAPE_CANAVERAL, fuel = 25, hull = 0, cargo = 40, status = ShuttleStatus.CRITICAL_FAILURE),
    Shuttle(id = 4, name = "Шаттл-4 «Борей»", spaceport = Spaceport.KOUROU, fuel = 100, hull = 100, cargo = 50, status = ShuttleStatus.DOCKED),
    Shuttle(id = 5, name = "Шаттл-5 «Антарес»", spaceport = Spaceport.TANEGASHIMA, fuel = 20, hull = 80, cargo = 10, status = ShuttleStatus.DOCKED),
    Shuttle(id = 6, name = "Шаттл-6 «Сириус»", spaceport = Spaceport.VOSTOCHNY, fuel = 50, hull = 30, cargo = 20, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 7, name = "Шаттл-7 «Кастор»", spaceport = Spaceport.BAIKONUR, fuel = 100, hull = 40, cargo = 0, status = ShuttleStatus.DOCKED),
    Shuttle(id = 8, name = "Шаттл-8 «Альтаир»", spaceport = Spaceport.CAPE_CANAVERAL, fuel = 100, hull = 100, cargo = 20, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 9, name = "Шаттл-9 «Ригель»", spaceport = Spaceport.KOUROU, fuel = 0, hull = 0, cargo = 50, status = ShuttleStatus.CRITICAL_FAILURE),
    Shuttle(id = 10, name = "Шаттл-10 «Денеб»", spaceport = Spaceport.TANEGASHIMA, fuel = 85, hull = 90, cargo = 0, status = ShuttleStatus.DOCKED),
    Shuttle(id = 11, name = "Шаттл-11 «Процион»", spaceport = Spaceport.VOSTOCHNY, fuel = 15, hull = 65, cargo = 30, status = ShuttleStatus.IN_FLIGHT),
    Shuttle(id = 12, name = "Шаттл-12 «Полярный»", spaceport = Spaceport.BAIKONUR),
)