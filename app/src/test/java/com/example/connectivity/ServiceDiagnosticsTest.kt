package com.example.connectivity

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class ServiceDiagnosticsTest {

    @Test
    fun classifyHttpStatus_mapsAllStandardCategories() {
        assertEquals(ServiceHealthCategory.OK, classifyHttpStatus(200))
        assertEquals(ServiceHealthCategory.OK, classifyHttpStatus(204))
        assertEquals(ServiceHealthCategory.UNAUTHORIZED_401, classifyHttpStatus(401))
        assertEquals(ServiceHealthCategory.FORBIDDEN_403, classifyHttpStatus(403))
        assertEquals(ServiceHealthCategory.NOT_FOUND_404, classifyHttpStatus(404))
        assertEquals(ServiceHealthCategory.RATE_LIMITED_429, classifyHttpStatus(429))
        assertEquals(ServiceHealthCategory.SERVER_ERROR_5XX, classifyHttpStatus(500))
        assertEquals(ServiceHealthCategory.SERVER_ERROR_5XX, classifyHttpStatus(503))
    }

    @Test
    fun classifyNetworkException_distinguishesDnsTlsTimeoutAndConnect() {
        assertEquals(ServiceHealthCategory.DNS_FAILURE, classifyNetworkException(UnknownHostException("no host")))
        assertEquals(ServiceHealthCategory.TLS_FAILURE, classifyNetworkException(SSLException("tls error")))
        assertEquals(ServiceHealthCategory.TIMEOUT, classifyNetworkException(SocketTimeoutException("timeout")))
        assertEquals(ServiceHealthCategory.NETWORK_ERROR, classifyNetworkException(ConnectException("refused")))
    }

    @Test
    fun mapNetworkCapabilities_preservesLastConnectedAndErrorDiagnostics() {
        val state = mapNetworkCapabilities(
            hasActiveNetwork = false,
            hasInternetCapability = false,
            isValidated = false,
            isMetered = false,
            lastError = "SecurityException",
            lastConnectedAtEpochMs = 1_700_000_000L,
        )
        assertEquals(ConnectivityStatus.OFFLINE, state.status)
        assertEquals("SecurityException", state.diagnostics.lastError)
        assertEquals(1_700_000_000L, state.lastConnectedAtEpochMs)
    }

    @Test
    fun runServiceDiagnostic_rejectsUnsafeAndNonPublicEndpoints() = runBlocking {
        val httpRes = runServiceDiagnostic("http://en.wikipedia.org/api/rest_v1/page/summary/Earth")
        assertFalse(httpRes.isReachable)
        assertEquals("IllegalArgumentException", httpRes.detail)

        val localRes = runServiceDiagnostic("https://127.0.0.1/status")
        assertFalse(localRes.isReachable)
        assertEquals("IllegalArgumentException", localRes.detail)
    }
}
