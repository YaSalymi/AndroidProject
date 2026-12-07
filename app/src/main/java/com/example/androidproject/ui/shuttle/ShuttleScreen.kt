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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
                onLoadCargo = onLoadCargo,
                onLaunch = onLaunch,
                onJump = onJump,
                onDock = onDock,
                onReset = onReset,
                onDelete = onDelete,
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
private fun ShuttleDetails(
    shuttle: Shuttle,
    onLoadCargo: () -> Unit,
    onLaunch: () -> Unit,
    onJump: () -> Unit,
    onDock: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (shuttle.isCritical) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.background
    }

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
            enabled = shuttle.canLaunch,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Начать экспедицию")
        }
        if (shuttle.needsMaintenance) {
            Text(
                text = "Для вылета требуется минимум ${ShuttleRules.MIN_LAUNCH_FUEL}% топлива и ${ShuttleRules.MIN_LAUNCH_HULL}% прочности корпуса.",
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
private fun ShuttleInFlightPreview() {
    MaterialTheme {
        ShuttleScreen(
            state = ShuttleUiState(
                shuttle = Shuttle(
                    id = 2,
                    name = "Шаттл-2 «Атлас»",
                    fuel = 75,
                    hull = 65,
                    cargo = 20,
                    status = ShuttleStatus.IN_FLIGHT,
                ),
            ),
            onLoadCargo = {},
            onLaunch = {},
            onJump = {},
            onDock = {},
            onReset = {},
            onDelete = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShuttleCriticalPreview() {
    MaterialTheme {
        ShuttleScreen(
            state = ShuttleUiState(
                shuttle = Shuttle(
                    id = 3,
                    name = "Шаттл-3 «Вега»",
                    fuel = 25,
                    hull = 0,
                    cargo = 40,
                    status = ShuttleStatus.CRITICAL_FAILURE,
                ),
            ),
            onLoadCargo = {},
            onLaunch = {},
            onJump = {},
            onDock = {},
            onReset = {},
            onDelete = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShuttleNotFoundPreview() {
    MaterialTheme {
        ShuttleScreen(
            state = ShuttleUiState(shuttle = null),
            onLoadCargo = {},
            onLaunch = {},
            onJump = {},
            onDock = {},
            onReset = {},
            onDelete = {},
            onBack = {},
        )
    }
}