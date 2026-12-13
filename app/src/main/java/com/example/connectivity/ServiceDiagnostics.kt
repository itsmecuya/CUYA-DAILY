package com.example.connectivity

import android.util.Log
import com.example.core.contracts.isValidSafeHttpsUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException

private const val TAG = "CUYA_CONNECTIVITY"

enum class ServiceHealthCategory {
    OK,
    UNAUTHORIZED_401,
    FORBIDDEN_403,
    NOT_FOUND_404,
    RATE_LIMITED_429,
    SERVER_ERROR_5XX,
    DNS_FAILURE,
    TLS_FAILURE,
    TIMEOUT,
    NETWORK_ERROR,
    HTTP_ERROR,
}

data class ServiceDiagnosticResult(
    val endpoint: String,
    val httpStatus: Int? = null,
    val durationMs: Long = 0L,
    val category: ServiceHealthCategory,
    val checkedAtEpochMs: Long = System.currentTimeMillis(),
    val detail: String = "",
) {
    val isReachable: Boolean
        get() = category == ServiceHealthCategory.OK
}

fun classifyHttpStatus(code: Int): ServiceHealthCategory = when (code) {
    in 200..299 -> ServiceHealthCategory.OK
    401 -> ServiceHealthCategory.UNAUTHORIZED_401
    403 -> ServiceHealthCategory.FORBIDDEN_403
    404 -> ServiceHealthCategory.NOT_FOUND_404
    429 -> ServiceHealthCategory.RATE_LIMITED_429
    in 500..599 -> ServiceHealthCategory.SERVER_ERROR_5XX
    else -> ServiceHealthCategory.HTTP_ERROR
}

fun classifyNetworkException(error: Throwable): ServiceHealthCategory = when (error) {
    is UnknownHostException -> ServiceHealthCategory.DNS_FAILURE
    is SSLException -> ServiceHealthCategory.TLS_FAILURE
    is SocketTimeoutException -> ServiceHealthCategory.TIMEOUT
    is ConnectException -> ServiceHealthCategory.NETWORK_ERROR
    else -> ServiceHealthCategory.NETWORK_ERROR
}

/**
 * On-demand, zero-PII HTTPS reachability check.
 * Kept strictly separate from Android's ConnectivityManager device status.
 */
suspend fun runServiceDiagnostic(
    endpoint: String = "https://en.wikipedia.org/api/rest_v1/page/summary/Earth",
    timeoutMs: Int = 6_000,
): ServiceDiagnosticResult = withContext(Dispatchers.IO) {
    val startMs = System.currentTimeMillis()
    val cleanEndpoint = endpoint.trim()
    runCatching {
        require(isValidSafeHttpsUrl(cleanEndpoint)) { "Only public HTTPS endpoints allowed." }
        val conn = (URL(cleanEndpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.0 (diagnostic check)")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val duration = System.currentTimeMillis() - startMs
            val category = classifyHttpStatus(code)
            safeLogDebug("diagnostic endpoint=$cleanEndpoint status=$code category=$category durationMs=$duration")
            ServiceDiagnosticResult(
                endpoint = cleanEndpoint,
                httpStatus = code,
                durationMs = duration,
                category = category,
                detail = "HTTP $code",
            )
        } finally {
            conn.disconnect()
        }
    }.getOrElse { err ->
        if (err is CancellationException) throw err
        val duration = System.currentTimeMillis() - startMs
        val category = classifyNetworkException(err)
        safeLogWarn("diagnostic failed endpoint=$cleanEndpoint category=$category errorType=${err.javaClass.simpleName} durationMs=$duration")
        ServiceDiagnosticResult(
            endpoint = cleanEndpoint,
            httpStatus = null,
            durationMs = duration,
            category = category,
            detail = err.javaClass.simpleName,
        )
    }
}

private fun safeLogDebug(message: String) {
    runCatching { Log.d(TAG, message) }
}

private fun safeLogWarn(message: String) {
    runCatching { Log.w(TAG, message) }
}
