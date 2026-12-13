package com.example.visuals

import android.content.Context
import android.graphics.BitmapFactory
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.serialization.Serializable

@Serializable
enum class VisualAssetKind {
    INLINE_VECTOR_CANVAS,
    PREBUNDLED_DRAWABLE,
    AUTHENTIC_DEVELOPER_IMAGE,
    REMOTE_JSON_DIAGRAM_SPEC,
}

@Serializable
enum class VisualContentType {
    CONCEPT_DIAGRAM,
    INFOGRAPHIC,
    VISUAL_SUMMARY,
    STORY_FLOW,
    SCENARIO_PREVIEW,
    PROGRESS_CHART,
    AUTHENTIC_BRAND,
    AUTHENTIC_QRIS,
}

@Serializable
enum class VisualDiagramArchetype {
    SHIELD_SIGNAL,
    DECISION_TREE,
    COMPASS_LOOP,
    CASHFLOW_CURVE,
    ORBIT_HYPOTHESIS,
    ECOSYSTEM_NODES,
}

@Serializable
data class VisualAssetEntry(
    val assetId: String,
    val title: String,
    val contentType: VisualContentType,
    val kind: VisualAssetKind,
    val domainId: String = "general",
    val archetype: VisualDiagramArchetype = VisualDiagramArchetype.COMPASS_LOOP,
    val version: Int = 1,
    val sha256Hex: String = "",
    val sizeBytes: Long = 0L,
    val attribution: String = "CUYA DAILY",
    val license: String = "Authentic / Local",
    val interactive: Boolean = false,
) {
    fun dedupKey(): String = "$assetId:v$version"
}

/**
 * Single verified source of truth for CUYA DAILY developer identity, links, and supplied binary asset integrity.
 */
object DeveloperIdentitySpec {
    const val DEVELOPER_NAME = "SURYA ALFARIZKY"
    const val DEVELOPER_HANDLE = "@ITSME.CUYA"
    const val DEVELOPER_LOCATION = "Bandar Lampung, Indonesia"
    const val APP_VERSION_DISPLAY = "1.7.0"

    const val URL_WEBSITE = "https://itsmecuya.vercel.app/"
    const val URL_WHATSAPP_CHANNEL = "https://whatsapp.com/channel/0029Vb9lh6PC6Zvq7Mq3H40d"
    const val URL_WHATSAPP_COMMUNITY = "https://chat.whatsapp.com/JPFnTYtMgWk3ZTT5zk7q7d?s=cl&p=a&iam=2"
    const val URL_WHATSAPP_CONTACT = "https://wa.me/628172300004"
    const val URL_INSTAGRAM = "https://www.instagram.com/itsme.cuya/"
    const val URL_TIKTOK = "https://www.tiktok.com/@itsme.cuya"
    const val URL_YOUTUBE = "https://www.youtube.com/@ITSME-CUYA"
    const val URL_TRAKTEER = "https://trakteer.id/itsme.cuya"
    const val URL_SAWERIA = "https://saweria.co/halocuya"

    const val QRIS_MERCHANT_LABEL = "PapSky`"
    const val QRIS_NMID = "ID1022193763185"

    const val LOGO_RESOURCE_NAME = "dev_cuya_logo"
    const val QRIS_RESOURCE_NAME = "dev_cuya_qris"
    const val LOGO_SHA256_HEX = "a83bf424bd8fb90fa005986cc5433e3a4ea34ed2ef3377cf84f8e574e890f680"
    const val QRIS_SHA256_HEX = "5b19eafb5ca4277574bb4b8807a9d3e9bfe715d595831e39f18ed8d8dddd4061"

    val ALL_VERIFIED_URLS: List<String> = listOf(
        URL_WEBSITE,
        URL_WHATSAPP_CHANNEL,
        URL_WHATSAPP_COMMUNITY,
        URL_WHATSAPP_CONTACT,
        URL_INSTAGRAM,
        URL_TIKTOK,
        URL_YOUTUBE,
        URL_TRAKTEER,
        URL_SAWERIA,
    )

    val BUILT_IN_ASSETS: List<VisualAssetEntry> = listOf(
        VisualAssetEntry(
            assetId = LOGO_RESOURCE_NAME,
            title = "CUYA DAILY Official Developer Monogram (CY)",
            contentType = VisualContentType.AUTHENTIC_BRAND,
            kind = VisualAssetKind.AUTHENTIC_DEVELOPER_IMAGE,
            sha256Hex = LOGO_SHA256_HEX,
            sizeBytes = 49_967L,
            attribution = "$DEVELOPER_NAME ($DEVELOPER_HANDLE)",
            license = "Author-Supplied Authentic Asset",
        ),
        VisualAssetEntry(
            assetId = QRIS_RESOURCE_NAME,
            title = "Official Voluntary Support QRIS ($QRIS_MERCHANT_LABEL)",
            contentType = VisualContentType.AUTHENTIC_QRIS,
            kind = VisualAssetKind.AUTHENTIC_DEVELOPER_IMAGE,
            sha256Hex = QRIS_SHA256_HEX,
            sizeBytes = 215_093L,
            attribution = "$DEVELOPER_NAME ($QRIS_MERCHANT_LABEL / NMID $QRIS_NMID)",
            license = "Author-Supplied Authentic QRIS",
        ),
    )
}

/**
 * Bounded, deduplicated registry index for inline visual assets and optional remote JSON diagram metadata.
 */
class VisualAssetCacheIndex(
    private val maxEntries: Int = 256,
) {
    private val entries = LinkedHashMap<String, VisualAssetEntry>()

    @Synchronized
    fun register(entry: VisualAssetEntry): Boolean {
        if (entry.assetId.isBlank() || entry.version < 1) return false
        val existing = entries[entry.assetId]
        if (existing != null &&
            existing.version >= entry.version &&
            (existing.sha256Hex == entry.sha256Hex || entry.sha256Hex.isBlank())
        ) {
            return false
        }
        if (existing == null && entries.size >= maxEntries) {
            val oldestKey = entries.keys.firstOrNull()
            if (oldestKey != null) entries.remove(oldestKey)
        }
        entries[entry.assetId] = entry
        return true
    }

    @Synchronized
    fun registerAll(list: List<VisualAssetEntry>): Int = list.count { register(it) }

    @Synchronized
    fun find(assetId: String): VisualAssetEntry? = entries[assetId]

    @Synchronized
    fun allEntries(): List<VisualAssetEntry> = entries.values.toList()

    @Synchronized
    fun totalEstimatedBytes(): Long = entries.values.sumOf { it.sizeBytes.coerceAtLeast(0L) }

    @Synchronized
    fun clearNonBundled() {
        val iterator = entries.entries.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next().value
            if (item.kind == VisualAssetKind.REMOTE_JSON_DIAGRAM_SPEC) {
                iterator.remove()
            }
        }
    }
}

fun archetypeForCategory(categoryId: String): VisualDiagramArchetype = when (categoryId) {
    "digital_intelligence" -> VisualDiagramArchetype.SHIELD_SIGNAL
    "thinking_decision_making" -> VisualDiagramArchetype.DECISION_TREE
    "life_personal_development" -> VisualDiagramArchetype.COMPASS_LOOP
    "money_entrepreneurship" -> VisualDiagramArchetype.CASHFLOW_CURVE
    "science_technology" -> VisualDiagramArchetype.ORBIT_HYPOTHESIS
    "world_civics_environment" -> VisualDiagramArchetype.ECOSYSTEM_NODES
    else -> VisualDiagramArchetype.COMPASS_LOOP
}

fun resolveDiagramNodesForLesson(
    categoryId: String,
    sectionHeadings: List<String>,
    isIndonesian: Boolean,
): List<String> {
    val cleaned = sectionHeadings
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .take(4)
        .map { heading ->
            if (heading.length <= 24) heading else heading.take(22).trimEnd() + "…"
        }
    if (cleaned.size >= 2) return cleaned
    return when (archetypeForCategory(categoryId)) {
        VisualDiagramArchetype.SHIELD_SIGNAL ->
            if (isIndonesian) listOf("Sinyal", "Verifikasi", "Batas Aman") else listOf("Signal", "Verify", "Safe Limit")
        VisualDiagramArchetype.DECISION_TREE ->
            if (isIndonesian) listOf("Masalah", "Opsi", "Dampak") else listOf("Problem", "Options", "Trade-off")
        VisualDiagramArchetype.COMPASS_LOOP ->
            if (isIndonesian) listOf("Pemicu", "Aksi Mikro", "Refleksi") else listOf("Cue", "Micro-Action", "Reflect")
        VisualDiagramArchetype.CASHFLOW_CURVE ->
            if (isIndonesian) listOf("Arus Masuk", "Buffer", "Nilai Jangka Panjang") else listOf("Inflow", "Buffer", "Compounding")
        VisualDiagramArchetype.ORBIT_HYPOTHESIS ->
            if (isIndonesian) listOf("Hipotesis", "Uji Bukti", "Kesimpulan") else listOf("Hypothesis", "Evidence", "Update")
        VisualDiagramArchetype.ECOSYSTEM_NODES ->
            if (isIndonesian) listOf("Individu", "Komunitas", "Dampak Sistem") else listOf("Individual", "Community", "System Impact")
    }
}

/**
 * Extracts a concise visual essence (1–2 sentences capped for fast scanning) without dropping full content.
 */
fun extractConciseEssence(body: String, maxChars: Int = 148): String {
    val clean = body.trim().replace(Regex("\\s+"), " ")
    if (clean.length <= maxChars) return clean
    val firstPeriod = clean.indexOf('.').takeIf { it in 24..maxChars }
    if (firstPeriod != null) {
        return clean.substring(0, firstPeriod + 1)
    }
    val cut = clean.take(maxChars).substringBeforeLast(' ').ifBlank { clean.take(maxChars) }
    return "$cut…"
}

fun formatCompactBytes(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    return when {
        safe < 1024L -> "$safe B"
        safe < 1024L * 1024L -> "${String.format(java.util.Locale.US, "%.1f", safe / 1024.0)} KB"
        else -> "${String.format(java.util.Locale.US, "%.2f", safe / (1024.0 * 1024.0))} MB"
    }
}

/**
 * Respects both system Animator Duration Scale = 0 and CUYA Accessible Calm Mode.
 */
@Composable
fun rememberPrefersReducedMotion(accessibleCalmMode: Boolean): Boolean {
    val context = LocalContext.current
    return remember(accessibleCalmMode, context) {
        if (accessibleCalmMode) return@remember true
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f)
        scale <= 0f
    }
}

/**
 * Low-RAM safe drawable bitmap decoder with automatic power-of-2 subsampling for 3 GB RAM devices.
 */
fun decodeSampledDrawableBitmap(
    context: Context,
    @DrawableRes resId: Int,
    targetMaxDimPx: Int,
): ImageBitmap? = runCatching {
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
    val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
    var sampleSize = 1
    val safeTarget = targetMaxDimPx.coerceAtLeast(64)
    while (maxDim / (sampleSize * 2) >= safeTarget) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
    }
    BitmapFactory.decodeResource(context.resources, resId, decodeOpts)?.asImageBitmap()
}.getOrNull()
