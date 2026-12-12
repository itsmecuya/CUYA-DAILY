package com.example.connectivity

/**
 * Unified UI status category combining Android ConnectivityManager state
 * with optional remote HTTPS service health (never conflating the two).
 */
enum class ConnectivityBadgeKind {
    CHECKING,
    CONNECTED,
    CONNECTED_SERVICE_ISSUE,
    LIMITED,
    OFFLINE,
}

data class ConnectivityPresentation(
    val kind: ConnectivityBadgeKind,
    val label: String,
    val helperNote: String? = null,
)

/**
 * Honest representation of an actual synchronization operation.
 * Never claim SYNCED unless a real sync operation completed.
 */
enum class SyncOperationState {
    NONE,
    PENDING,
    FAILED,
    SYNCED,
}

fun shouldShowSyncIndicator(state: SyncOperationState): Boolean =
    state == SyncOperationState.PENDING || state == SyncOperationState.FAILED

/**
 * Maps the single source of truth [ConnectivityState] (from NetworkMonitor)
 * into user-facing bilingual status text for technical diagnostics and
 * contextual feedback.
 *
 * Normal Home browsing does NOT render permanent connectivity badges.
 */
fun resolveConnectivityPresentation(
    connectivity: ConnectivityState,
    isIndonesian: Boolean,
    lastDiagnostic: ServiceDiagnosticResult? = null,
    hasLocalCacheHint: Boolean = true,
): ConnectivityPresentation = when (connectivity.status) {
    ConnectivityStatus.CHECKING -> ConnectivityPresentation(
        kind = ConnectivityBadgeKind.CHECKING,
        label = if (isIndonesian) "Memeriksa koneksi..." else "Checking connection...",
        helperNote = if (isIndonesian) {
            "Offline-first: materi lokal tetap tersedia"
        } else {
            "Offline-first: local content stays ready"
        },
    )

    ConnectivityStatus.CONNECTED -> {
        if (lastDiagnostic != null && !lastDiagnostic.isReachable) {
            val detail = lastDiagnostic.httpStatus?.let { "HTTP $it" } ?: lastDiagnostic.category.name
            ConnectivityPresentation(
                kind = ConnectivityBadgeKind.CONNECTED_SERVICE_ISSUE,
                label = if (isIndonesian) "Online • Layanan bermasalah ($detail)" else "Online • Service issue ($detail)",
                helperNote = if (isIndonesian) {
                    "Internet perangkat aktif, tetapi layanan eksternal gagal merespons"
                } else {
                    "Device internet is active, but the external service did not respond"
                },
            )
        } else {
            ConnectivityPresentation(
                kind = ConnectivityBadgeKind.CONNECTED,
                label = if (isIndonesian) "Online • Offline-first" else "Online • Offline-first",
                helperNote = if (isIndonesian) {
                    "Terhubung • fitur lokal tetap bisa dipakai tanpa internet"
                } else {
                    "Connected • local features stay usable without internet"
                },
            )
        }
    }

    ConnectivityStatus.LIMITED -> ConnectivityPresentation(
        kind = ConnectivityBadgeKind.LIMITED,
        label = if (isIndonesian) "Koneksi terbatas • Mode lokal aktif" else "Limited connection • Local mode active",
        helperNote = if (isIndonesian) {
            "Semua fitur lokal tetap aktif sementara jaringan divalidasi"
        } else {
            "All local features stay active while network is validated"
        },
    )

    ConnectivityStatus.OFFLINE -> ConnectivityPresentation(
        kind = ConnectivityBadgeKind.OFFLINE,
        label = when {
            isIndonesian && hasLocalCacheHint -> "Offline • Data & cache lokal tersedia"
            isIndonesian -> "Offline • Materi lokal tersedia"
            hasLocalCacheHint -> "Offline • Local data & cache ready"
            else -> "Offline • Local content ready"
        },
        helperNote = if (isIndonesian) {
            "Tidak ada internet • seluruh konten lokal tetap dapat digunakan"
        } else {
            "No internet • all local content remains usable"
        },
    )
}

/**
 * Generates a concise, honest contextual message ONLY when a user-initiated
 * internet-dependent operation cannot complete.
 *
 * Strictly distinguishes:
 * - device offline / no validated internet
 * - remote API/service failure while device IS connected
 */
fun resolveContextualActionError(
    connectivity: ConnectivityState,
    isIndonesian: Boolean,
    httpStatus: Int? = null,
    serviceCategory: ServiceHealthCategory? = null,
): String = when {
    connectivity.status == ConnectivityStatus.OFFLINE -> {
        if (isIndonesian) {
            "Tidak dapat terhubung ke internet saat ini. Pencarian dan data lokal Anda tetap aman."
        } else {
            "Unable to connect right now. Your input and local data remain safe."
        }
    }

    connectivity.status == ConnectivityStatus.LIMITED -> {
        if (isIndonesian) {
            "Koneksi internet terbatas sehingga permintaan belum selesai. Coba lagi saat jaringan stabil."
        } else {
            "Your connection is limited, so this request could not finish. Please try again shortly."
        }
    }

    httpStatus != null && httpStatus >= 500 -> {
        if (isIndonesian) {
            "Layanan sedang mengalami gangguan (HTTP $httpStatus). Koneksi perangkat aktif — coba lagi sebentar."
        } else {
            "The service is temporarily unavailable (HTTP $httpStatus). Your device is connected — please try again."
        }
    }

    serviceCategory == ServiceHealthCategory.TIMEOUT -> {
        if (isIndonesian) {
            "Waktu permintaan habis. Coba lagi beberapa saat lagi."
        } else {
            "The request timed out. Please try again in a moment."
        }
    }

    serviceCategory == ServiceHealthCategory.TLS_FAILURE || serviceCategory == ServiceHealthCategory.DNS_FAILURE -> {
        if (isIndonesian) {
            "Layanan sumber tidak dapat dijangkau saat ini. Coba lagi nanti."
        } else {
            "The source service could not be reached right now. Please try again later."
        }
    }

    else -> {
        if (isIndonesian) {
            "Permintaan belum dapat diselesaikan. Input Anda tetap tersimpan — silakan coba lagi."
        } else {
            "This request could not be completed. Your input is preserved — please try again."
        }
    }
}
