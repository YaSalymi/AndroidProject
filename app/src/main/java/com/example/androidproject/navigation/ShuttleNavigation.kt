package com.example.androidproject.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.androidproject.data.ShuttleRepository
import com.example.androidproject.ui.fleet.FleetRoute
import com.example.androidproject.ui.shuttle.ShuttleRoute
import kotlinx.serialization.Serializable

@Serializable
data object FleetKey : NavKey

@Serializable
data class ShuttleKey(val shuttleId: Int) : NavKey

@Composable
fun ShuttleNavigation(
    repository: ShuttleRepository,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(FleetKey)
    val navigateBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = navigateBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<FleetKey> {
                FleetRoute(
                    repository = repository,
                    onOpenShuttle = { id ->
                        val target = ShuttleKey(id)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                )
            }
            entry<ShuttleKey> { key ->
                ShuttleRoute(
                    shuttleId = key.shuttleId,
                    repository = repository,
                    onBack = navigateBack,
                )
            }
        },
        modifier = modifier,
    )
}