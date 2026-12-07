package com.example.androidproject.ui.fleet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidproject.data.Shuttle
import com.example.androidproject.data.ShuttleRepository
import com.example.androidproject.data.ShuttleRules
import com.example.androidproject.data.ShuttleStatus
import com.example.androidproject.data.startShuttles

@Composable
fun FleetRoute(
    repository: ShuttleRepository,
    onOpenShuttle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel { FleetViewModel(repository) }
    FleetScreen(
        state = viewModel.uiState,
        onShuttleClick = onOpenShuttle,
        onAddShuttle = viewModel::onAddShuttle,
        onDeleteShuttle = viewModel::onDeleteShuttle,
        modifier = modifier,
    )
}

@Composable
fun FleetScreen(
    state: FleetUiState,
    onShuttleClick: (Int) -> Unit,
    onAddShuttle: () -> Unit,
    onDeleteShuttle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            FleetHeader(
                totalCount = state.totalCount,
                inFlightCount = state.inFlightCount,
                criticalCount = state.criticalCount,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddShuttle) {
                Text("+ Новый шаттл")
            }
        },
    ) { innerPadding ->
        if (state.shuttles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Во флоте нет шаттлов. Нажмите «+ Новый шаттл», чтобы добавить корабль.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 12.dp,
                    end = 16.dp,
                    bottom = 88.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = state.shuttles,
                    key = { it.id },
                ) { shuttle ->
                    ShuttleRow(
                        shuttle = shuttle,
                        onClick = { onShuttleClick(shuttle.id) },
                        onDelete = { onDeleteShuttle(shuttle.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun FleetHeader(
    totalCount: Int,
    inFlightCount: Int,
    criticalCount: Int,
) {
    Surface(tonalElevation = 2.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Флот грузовых шаттлов",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Всего: $totalCount · В полёте: $inFlightCount · Авария: $criticalCount",
                style = MaterialTheme.typography.bodySmall,
                color = if (criticalCount > 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = if (criticalCount > 0) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun ShuttleRow(
    shuttle: Shuttle,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        shuttle.isCritical -> MaterialTheme.colorScheme.errorContainer
        shuttle.needsMaintenance -> MaterialTheme.colorScheme.tertiaryContainer
        shuttle.status == ShuttleStatus.IN_FLIGHT -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val statusColor = when {
        shuttle.isCritical -> MaterialTheme.colorScheme.error
        shuttle.needsMaintenance -> MaterialTheme.colorScheme.onTertiaryContainer
        shuttle.status == ShuttleStatus.IN_FLIGHT -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val warningText = when {
        shuttle.isCritical -> "ТРЕВОГА: корпус разрушен, требуется сброс"
        shuttle.needsMaintenance -> "Не готов к вылету: требуется ТО"
        shuttle.isOneJumpFromFailure -> "Внимание: 1 прыжок до аварии"
        shuttle.status == ShuttleStatus.IN_FLIGHT && !shuttle.canJump -> "Недостаточно топлива для прыжка"
        shuttle.cargo == ShuttleRules.MAX_CARGO -> "Трюм заполнен"
        else -> null
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (shuttle.isCritical) 4.dp else 1.dp),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shuttle.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = shuttle.status.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Удалить")
                }
            }

            if (warningText != null) {
                Text(
                    text = warningText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (shuttle.isCritical || shuttle.isOneJumpFromFailure) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Топливо: ${shuttle.fuel}%",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    LinearProgressIndicator(
                        progress = { shuttle.fuel / ShuttleRules.MAX_FUEL.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Корпус: ${shuttle.hull}%",
                        style = MaterialTheme.typography.bodySmall,
                    )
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
            }

            Text(
                text = "Трюм: ${shuttle.cargo} / ${ShuttleRules.MAX_CARGO} т",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FleetScreenPreview() {
    MaterialTheme {
        FleetScreen(
            state = FleetUiState(shuttles = startShuttles().take(5)),
            onShuttleClick = {},
            onAddShuttle = {},
            onDeleteShuttle = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyFleetScreenPreview() {
    MaterialTheme {
        FleetScreen(
            state = FleetUiState(shuttles = emptyList()),
            onShuttleClick = {},
            onAddShuttle = {},
            onDeleteShuttle = {},
        )
    }
}