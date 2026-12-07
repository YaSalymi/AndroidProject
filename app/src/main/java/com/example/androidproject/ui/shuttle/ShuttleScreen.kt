package com.example.androidproject.ui.shuttle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidproject.data.Shuttle
import com.example.androidproject.data.ShuttleRepository
import com.example.androidproject.data.ShuttleRules
import com.example.androidproject.data.ShuttleStatus
import com.example.androidproject.data.Spaceport
import com.example.androidproject.data.SpaceportWeather
import com.example.androidproject.ui.fleet.WeatherUiState

@Composable
fun ShuttleRoute(
    shuttleId: Int,
    repository: ShuttleRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel { ShuttleViewModel(shuttleId, repository) }
    ShuttleScreen(
        state = viewModel.uiState,
        onLoadCargo = viewModel::onLoadCargo,
        onLaunch = viewModel::onLaunch,
        onJump = viewModel::onJump,
        onDock = viewModel::onDock,
        onReset = viewModel::onReset,
        onDelete = {
            viewModel.onDelete()
            onBack()
        },
        onRetryWeather = viewModel::onRetryWeather,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun ShuttleScreen(
    state: ShuttleUiState,
    onLoadCargo: () -> Unit,
    onLaunch: () -> Unit,
    onJump: () -> Unit,
    onDock: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
    onRetryWeather: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shuttle = state.shuttle
    Scaffold(
        modifier = modifier,
        topBar = {
            ShuttleTopBar(
                title = shuttle?.name ?: "Терминал шаттла",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        if (shuttle == null) {
            ShuttleNotFound(
                onBack = onBack,
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            ShuttleDetails(
                shuttle = shuttle,
                weatherState = state.weatherState,
                loadedWeather = state.loadedWeather,
                onLoadCargo = onLoadCargo,
                onLaunch = onLaunch,
                onJump = onJump,
                onDock = onDock,
                onReset = onReset,
                onDelete = onDelete,
                onRetryWeather = onRetryWeather,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun ShuttleTopBar(
    title: String,
    onBack: () -> Unit,
) {
    Surface(tonalElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextButton(onClick = onBack) {
                Text("← Назад")
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ShuttleNotFound(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Шаттл не найден",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Возможно, корабль был списан или данные в памяти были сброшены системой.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onBack) {
            Text("Вернуться к списку флота")
        }
    }
}

@Composable
private fun SpaceportTelemetryCard(
    spaceport: Spaceport,
    weatherState: WeatherUiState,
    onRetry: () -> Unit,
) {
    val containerColor = when (weatherState) {
        is WeatherUiState.Loading -> MaterialTheme.colorScheme.surfaceContainerHigh
        is WeatherUiState.Content -> if (weatherState.weather.isLaunchAllowed) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        }
        is WeatherUiState.Error -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Метеосводка · «${spaceport.title}»",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                val showButton = weatherState !is WeatherUiState.Error || weatherState.canRetry
                if (showButton) {
                    TextButton(
                        onClick = onRetry,
                        enabled = weatherState !is WeatherUiState.Loading,
                    ) {
                        Text(if (weatherState is WeatherUiState.Error) "Повторить" else "Обновить")
                    }
                }
            }

            when (weatherState) {
                WeatherUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                        Text(
                            text = "Получаем данные метеостанции...",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                is WeatherUiState.Content -> {
                    val w = weatherState.weather
                    Text(
                        text = "Температура: ${w.temperatureCelsius}°C · Ветер: ${w.windSpeedKmh} км/ч · Облачность: ${w.cloudCoverPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    val clearanceText = when {
                        !w.isLaunchAllowed ->
                            "ЗАПРЕТ СТАРТА: ветер превышает ${ShuttleRules.MAX_SAFE_WIND_KMH} км/ч."
                        w.extraLaunchFuelCost > 0 ->
                            "Сложные метеоусловия: при старте расходуется +${w.extraLaunchFuelCost}% топлива."
                        else ->
                            "Благоприятное окно запуска: расход топлива на старт 0%."
                    }
                    Text(
                        text = clearanceText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (!w.isLaunchAllowed) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                    )
                }
                is WeatherUiState.Error -> {
                    Text(
                        text = weatherState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = "Автономный режим: бортовые системы работают без поправки на погоду.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShuttleDetails(
    shuttle: Shuttle,
    weatherState: WeatherUiState,
    loadedWeather: SpaceportWeather?,
    onLoadCargo: () -> Unit,
    onLaunch: () -> Unit,
    onJump: () -> Unit,
    onDock: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
    onRetryWeather: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (shuttle.isCritical) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.background
    }

    val canLaunchNow = shuttle.canLaunchWith(loadedWeather)
    val requiredFuel = shuttle.requiredLaunchFuel(loadedWeather)
    val extraFuel = loadedWeather?.extraLaunchFuelCost ?: 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Бортовой терминал «${shuttle.name}»",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        SpaceportTelemetryCard(
            spaceport = shuttle.spaceport,
            weatherState = weatherState,
            onRetry = onRetryWeather,
        )

        if (shuttle.isCritical) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "ТРЕВОГА: Корпус разрушен! Автоматика заблокировала основные функции шаттла.",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Статус: ${shuttle.status.label}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (shuttle.isCritical) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Топливо:")
                        Text("${shuttle.fuel} / ${ShuttleRules.MAX_FUEL}%")
                    }
                    LinearProgressIndicator(
                        progress = { shuttle.fuel / ShuttleRules.MAX_FUEL.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Целостность корпуса:")
                        Text("${shuttle.hull} / ${ShuttleRules.MAX_HULL}%")
                    }
                    LinearProgressIndicator(
                        progress = { shuttle.hull / ShuttleRules.MAX_HULL.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (shuttle.hull < ShuttleRules.LOW_HULL_THRESHOLD) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Загрузка трюма:")
                    Text("${shuttle.cargo} / ${ShuttleRules.MAX_CARGO} т")
                }
            }
        }

        Text(
            text = "Панель управления",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        Button(
            onClick = onLoadCargo,
            enabled = shuttle.canLoadCargo,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Загрузить контейнер (+${ShuttleRules.CARGO_STEP} т)")
        }

        Button(
            onClick = onLaunch,
            enabled = canLaunchNow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (extraFuel > 0) {
                    "Начать экспедицию (-$extraFuel% топл. на погоду)"
                } else {
                    "Начать экспедицию"
                },
            )
        }
        if (shuttle.status == ShuttleStatus.DOCKED && !canLaunchNow) {
            val blockReason = if (loadedWeather != null && !loadedWeather.isLaunchAllowed) {
                "Вылет запрещён метеоцентром: скорость ветра превышает ${ShuttleRules.MAX_SAFE_WIND_KMH} км/ч."
            } else {
                "Для вылета требуется минимум $requiredFuel% топлива и ${ShuttleRules.MIN_LAUNCH_HULL}% прочности корпуса."
            }
            Text(
                text = blockReason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Button(
            onClick = onJump,
            enabled = shuttle.canJump,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Совершить гиперпрыжок (-${ShuttleRules.JUMP_FUEL_COST}% топл., -${ShuttleRules.JUMP_HULL_DAMAGE}% корп.)")
        }

        Button(
            onClick = onDock,
            enabled = shuttle.canDock,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Пристыковаться к доку")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onReset,
            modifier = Modifier.fillMaxWidth(),
            colors = if (shuttle.isCritical) {
                ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            } else {
                ButtonDefaults.outlinedButtonColors()
            },
        ) {
            Text(
                if (shuttle.isCritical) {
                    "Аварийная эвакуация и ремонт (Сброс)"
                } else {
                    "Техническое обслуживание (Сброс)"
                },
            )
        }

        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
        ) {
            Text("Списать шаттл (Удалить из флота)")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShuttleDockedWeatherPreview() {
    MaterialTheme {
        ShuttleScreen(
            state = ShuttleUiState(
                shuttle = Shuttle(
                    id = 1,
                    name = "Шаттл-1 «Орион»",
                    spaceport = Spaceport.VOSTOCHNY,
                    fuel = 100,
                    hull = 100,
                    cargo = 20,
                    status = ShuttleStatus.DOCKED,
                ),
                weatherState = WeatherUiState.Content(
                    SpaceportWeather(
                        spaceport = Spaceport.VOSTOCHNY,
                        temperatureCelsius = -6.0,
                        windSpeedKmh = 24.5,
                        cloudCoverPercent = 80,
                    ),
                ),
            ),
            onLoadCargo = {},
            onLaunch = {},
            onJump = {},
            onDock = {},
            onReset = {},
            onDelete = {},
            onRetryWeather = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShuttleOfflineErrorPreview() {
    MaterialTheme {
        ShuttleScreen(
            state = ShuttleUiState(
                shuttle = Shuttle(
                    id = 2,
                    name = "Шаттл-2 «Атлас»",
                    spaceport = Spaceport.BAIKONUR,
                    fuel = 75,
                    hull = 65,
                    cargo = 20,
                    status = ShuttleStatus.IN_FLIGHT,
                ),
                weatherState = WeatherUiState.Error(
                    message = "Нет сети: не удалось получить метеосводку космодрома «Байконур».",
                    canRetry = true,
                ),
            ),
            onLoadCargo = {},
            onLaunch = {},
            onJump = {},
            onDock = {},
            onReset = {},
            onDelete = {},
            onRetryWeather = {},
            onBack = {},
        )
    }
}