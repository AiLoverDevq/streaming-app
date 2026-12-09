package com.vesper.app.tv

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

internal sealed interface AppRoute {
    data object Home : AppRoute

    data class Details(
        val mediaId: String,
        val originRowId: String?,
        val originMediaId: String?,
    ) : AppRoute {
        init {
            require(mediaId.isNotBlank()) { "A details route needs a media ID." }
        }
    }

    data class Player(val mediaId: String) : AppRoute {
        init {
            require(mediaId.isNotBlank()) { "A player route needs a media ID." }
        }
    }
}

internal data class AppNavigationState(
    val routes: List<AppRoute> = listOf(AppRoute.Home),
) {
    init {
        require(routes.isNotEmpty()) { "The app navigation stack cannot be empty." }
        require(routes.first() == AppRoute.Home) { "Home must remain the navigation root." }
    }

    val current: AppRoute get() = routes.last()

    fun navigate(route: AppRoute): AppNavigationState =
        if (route == current) this else copy(routes = routes + route)

    fun back(): AppNavigationState =
        if (routes.size > 1) copy(routes = routes.dropLast(1)) else this
}

internal fun encodeAppNavigationState(state: AppNavigationState): List<String> =
    state.routes.flatMap { route ->
        when (route) {
            AppRoute.Home -> listOf("home", "", "", "")
            is AppRoute.Details -> listOf(
                "details", route.mediaId, route.originRowId.orEmpty(), route.originMediaId.orEmpty(),
            )
            is AppRoute.Player -> listOf("player", route.mediaId, "", "")
        }
    }

internal fun decodeAppNavigationState(saved: List<String>): AppNavigationState {
    val routes = saved.chunked(4).mapNotNull { parts ->
        if (parts.size != 4) return@mapNotNull null
        when (parts[0]) {
            "home" -> AppRoute.Home
            "details" -> parts[1].takeIf(String::isNotBlank)?.let {
                AppRoute.Details(it, parts[2].ifBlank { null }, parts[3].ifBlank { null })
            }
            "player" -> parts[1].takeIf(String::isNotBlank)?.let(AppRoute::Player)
            else -> null
        }
    }
    return AppNavigationState(
        routes = routes.takeIf { it.firstOrNull() == AppRoute.Home } ?: listOf(AppRoute.Home),
    )
}

internal val AppNavigationStateSaver: Saver<AppNavigationState, Any> = listSaver<AppNavigationState, String>(
    save = { encodeAppNavigationState(it) },
    restore = ::decodeAppNavigationState,
)
