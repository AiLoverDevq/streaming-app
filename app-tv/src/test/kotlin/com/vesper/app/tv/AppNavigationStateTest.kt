package com.vesper.app.tv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AppNavigationStateTest {
    @Test
    fun detailsAndPlayerBackRestoreTheOriginatingHomeItem() {
        val origin = AppRoute.Details(
            mediaId = "quiet-atlas",
            originRowId = "fresh-discoveries",
            originMediaId = "quiet-atlas",
        )
        val home = AppNavigationState()
        val details = home.navigate(origin)
        val player = details.navigate(AppRoute.Player("local-sample"))

        assertEquals(AppRoute.Player("local-sample"), player.current)
        assertEquals(origin, player.back().current)
        assertEquals(AppRoute.Home, player.back().back().current)
        assertEquals("fresh-discoveries", origin.originRowId)
        assertEquals("quiet-atlas", origin.originMediaId)
    }

    @Test
    fun navigatingToCurrentRouteDoesNotDuplicateBackStack() {
        val state = AppNavigationState().navigate(AppRoute.Details("quiet-atlas", null, null))

        assertEquals(state, state.navigate(state.current))
        assertEquals(2, state.routes.size)
    }

    @Test
    fun routeIdsMustNotBeBlank() {
        assertThrows(IllegalArgumentException::class.java) { AppRoute.Player(" ") }
        assertThrows(IllegalArgumentException::class.java) { AppRoute.Details("", null, null) }
    }

    @Test
    fun navigationStackSurvivesSaveAndRestore() {
        val state = AppNavigationState()
            .navigate(AppRoute.Details("quiet-atlas", "fresh-discoveries", "quiet-atlas"))
            .navigate(AppRoute.Player("local-sample"))
        val encoded = encodeAppNavigationState(state)
        val restored = decodeAppNavigationState(encoded)

        assertEquals(state, restored)
        assertEquals(AppRoute.Player("local-sample"), restored?.current)
    }

}
