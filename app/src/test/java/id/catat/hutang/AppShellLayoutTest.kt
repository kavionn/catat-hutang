package id.catat.hutang

import id.catat.hutang.ui.DetailUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppShellLayoutTest {

    @Test
    fun snackbarBottomClearance_liftsAboveFabsAndDockedActionBars() {
        val home = snackbarBottomClearanceDp(currentRoute = ROUTE_HOME)
        val ledger = snackbarBottomClearanceDp(currentRoute = ROUTE_LEDGER)
        val detail = snackbarBottomClearanceDp(currentRoute = ROUTE_DETAIL)
        val form = snackbarBottomClearanceDp(currentRoute = ROUTE_FORM)
        // FAB / docked bottom action height (~56-64dp) + margin (~16-20dp) -> clearance must exceed 74dp
        assertTrue(home > 74)
        assertTrue(ledger > 74)
        assertTrue(detail > 74)
        assertTrue(form > 74)
    }

    @Test
    fun snackbarBottomClearance_zeroWhenNoBottomActionOverlayIsVisible() {
        assertEquals(0, snackbarBottomClearanceDp(ROUTE_SETTINGS))
        assertEquals(0, snackbarBottomClearanceDp(ROUTE_PERSON))
        assertEquals(0, snackbarBottomClearanceDp(null))
    }

    @Test
    fun detailUiState_distinguishesLoadingFromNotFound() {
        val loading: DetailUiState<String> = DetailUiState.Loading
        val notFound: DetailUiState<String> = DetailUiState.NotFound
        val ready: DetailUiState<String> = DetailUiState.Ready("ok")

        assertNotEquals(loading, notFound)
        assertNotEquals(loading, ready)
        assertNotEquals(notFound, ready)
        assertEquals("ok", (ready as DetailUiState.Ready).data)
    }
}
