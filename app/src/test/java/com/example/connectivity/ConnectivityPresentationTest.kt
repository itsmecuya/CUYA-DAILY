package com.example.connectivity

import com.example.i18n.EnglishAppStrings
import com.example.i18n.IndonesianAppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectivityPresentationTest {

    @Test
    fun checkingStateReturnsCheckingLabelInBothLanguages() {
        val state = ConnectivityState(status = ConnectivityStatus.CHECKING)
        val id = resolveConnectivityPresentation(state, isIndonesian = true)
        val en = resolveConnectivityPresentation(state, isIndonesian = false)

        assertEquals(ConnectivityBadgeKind.CHECKING, id.kind)
        assertEquals(ConnectivityBadgeKind.CHECKING, en.kind)
        assertTrue(id.label.contains("Memeriksa"))
        assertTrue(en.label.contains("Checking"))
    }

    @Test
    fun connectedStateNeverShowsOfflineModeActive() {
        val state = ConnectivityState(
            status = ConnectivityStatus.CONNECTED,
            diagnostics = ConnectivityDiagnostics(
                transport = NetworkTransport.WIFI,
                hasInternetCapability = true,
                isValidated = true,
                isCaptivePortal = false,
                isMetered = false,
                sdkInt = 33,
            ),
        )
        val diagOk = ServiceDiagnosticResult(
            endpoint = "https://en.wikipedia.org/api/rest_v1/page/summary/Earth",
            httpStatus = 200,
            durationMs = 132,
            category = ServiceHealthCategory.OK,
        )

        val id = resolveConnectivityPresentation(state, isIndonesian = true, lastDiagnostic = diagOk)
        val en = resolveConnectivityPresentation(state, isIndonesian = false, lastDiagnostic = diagOk)

        assertEquals(ConnectivityBadgeKind.CONNECTED, id.kind)
        assertEquals(ConnectivityBadgeKind.CONNECTED, en.kind)
        assertTrue(id.label.contains("Online"))
        assertTrue(en.label.contains("Online"))
        assertFalse(id.label.contains("Mode Offline Aktif", ignoreCase = true))
        assertFalse(en.label.contains("Offline Mode Active", ignoreCase = true))
    }

    @Test
    fun connectedWithApi503ShowsServiceIssueNotOffline() {
        val state = ConnectivityState(status = ConnectivityStatus.CONNECTED)
        val diag503 = ServiceDiagnosticResult(
            endpoint = "https://en.wikipedia.org/api/rest_v1/page/summary/Earth",
            httpStatus = 503,
            durationMs = 410,
            category = ServiceHealthCategory.SERVER_ERROR_5XX,
        )

        val id = resolveConnectivityPresentation(state, isIndonesian = true, lastDiagnostic = diag503)
        val en = resolveConnectivityPresentation(state, isIndonesian = false, lastDiagnostic = diag503)

        assertEquals(ConnectivityBadgeKind.CONNECTED_SERVICE_ISSUE, id.kind)
        assertEquals(ConnectivityBadgeKind.CONNECTED_SERVICE_ISSUE, en.kind)
        assertTrue(id.label.contains("Online"))
        assertTrue(id.label.contains("HTTP 503"))
        assertTrue(en.label.contains("Online"))
        assertTrue(en.label.contains("HTTP 503"))
    }

    @Test
    fun limitedStateReturnsLimitedLabelInBothLanguages() {
        val state = ConnectivityState(status = ConnectivityStatus.LIMITED)
        val id = resolveConnectivityPresentation(state, isIndonesian = true)
        val en = resolveConnectivityPresentation(state, isIndonesian = false)

        assertEquals(ConnectivityBadgeKind.LIMITED, id.kind)
        assertEquals(ConnectivityBadgeKind.LIMITED, en.kind)
        assertTrue(id.label.contains("terbatas", ignoreCase = true))
        assertTrue(en.label.contains("Limited", ignoreCase = true))
    }

    @Test
    fun offlineStateDistinguishesCacheAvailability() {
        val state = ConnectivityState(status = ConnectivityStatus.OFFLINE)

        val idCached = resolveConnectivityPresentation(state, isIndonesian = true, hasLocalCacheHint = true)
        val idNoCache = resolveConnectivityPresentation(state, isIndonesian = true, hasLocalCacheHint = false)
        val enCached = resolveConnectivityPresentation(state, isIndonesian = false, hasLocalCacheHint = true)
        val enNoCache = resolveConnectivityPresentation(state, isIndonesian = false, hasLocalCacheHint = false)

        assertEquals(ConnectivityBadgeKind.OFFLINE, idCached.kind)
        assertTrue(idCached.label.contains("cache", ignoreCase = true))
        assertFalse(idNoCache.label.contains("cache", ignoreCase = true))
        assertTrue(enCached.label.contains("cache", ignoreCase = true))
        assertFalse(enNoCache.label.contains("cache", ignoreCase = true))
    }

    @Test
    fun staticStringsUseCalmProductCopyNotTechnicalConnectivityBadges() {
        assertFalse(IndonesianAppStrings.offlineBadgeTitle.contains("Mode Offline Aktif", ignoreCase = true))
        assertFalse(EnglishAppStrings.offlineBadgeTitle.contains("Offline Mode Active", ignoreCase = true))
        assertFalse(IndonesianAppStrings.offlineBadgeTitle.contains("Offline-First", ignoreCase = true))
        assertFalse(EnglishAppStrings.offlineBadgeTitle.contains("Offline-First", ignoreCase = true))
        assertTrue(IndonesianAppStrings.offlineBadgeTitle.contains("Privat", ignoreCase = true))
        assertTrue(EnglishAppStrings.offlineBadgeTitle.contains("Private", ignoreCase = true))
    }

    @Test
    fun contextualActionErrorDistinguishesOfflineFromApi503() {
        val offline = ConnectivityState(status = ConnectivityStatus.OFFLINE)
        val connected = ConnectivityState(status = ConnectivityStatus.CONNECTED)

        val offlineId = resolveContextualActionError(offline, isIndonesian = true)
        val offlineEn = resolveContextualActionError(offline, isIndonesian = false)
        assertTrue(offlineId.contains("aman", ignoreCase = true))
        assertTrue(offlineEn.contains("safe", ignoreCase = true))
        assertFalse(offlineId.contains("HTTP 503"))

        val api503Id = resolveContextualActionError(connected, isIndonesian = true, httpStatus = 503)
        val api503En = resolveContextualActionError(connected, isIndonesian = false, httpStatus = 503)
        assertTrue(api503Id.contains("HTTP 503"))
        assertTrue(api503Id.contains("perangkat aktif", ignoreCase = true))
        assertTrue(api503En.contains("HTTP 503"))
        assertTrue(api503En.contains("connected", ignoreCase = true))
    }

    @Test
    fun syncIndicatorOnlyShownWhenPendingOrFailed() {
        assertFalse(shouldShowSyncIndicator(SyncOperationState.NONE))
        assertFalse(shouldShowSyncIndicator(SyncOperationState.SYNCED))
        assertTrue(shouldShowSyncIndicator(SyncOperationState.PENDING))
        assertTrue(shouldShowSyncIndicator(SyncOperationState.FAILED))
    }
}
