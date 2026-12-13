package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.CuyaUiState
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.DeveloperActionLinkRow
import com.example.ui.components.DeveloperLogoMark
import com.example.ui.components.developerSocialIcon
import com.example.ui.components.openExternalDeveloperUrl
import com.example.ui.theme.LocalCuyaColors
import com.example.visuals.DeveloperIdentitySpec
import com.example.visuals.decodeSampledDrawableBitmap

@Composable
fun DeveloperProfileScreen(
    state: CuyaUiState,
    onBack: () -> Unit,
    onShowNotice: (String) -> Unit,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val extra = LocalCuyaColors.current
    val isId = state.preferences.language == AppLanguage.ID
    var qrisFullScreenOpen by rememberSaveable { mutableStateOf(false) }

    // Subsampled QRIS thumbnail (~440x620) for minimal RAM (<1.2 MB) while preserving crystal crisp scan patterns
    val qrisPreviewBitmap = remember(context) {
        decodeSampledDrawableBitmap(context, R.drawable.dev_cuya_qris, 620)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("developer_profile_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = state.strings.backCd)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isId) "Identitas & Dukungan Pengembang" else "Developer Identity & Support",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${DeveloperIdentitySpec.DEVELOPER_HANDLE} • ${DeveloperIdentitySpec.DEVELOPER_LOCATION}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Authentic Brand & Developer Hero Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth().testTag("developer_identity_card"),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    DeveloperLogoMark(sizeDp = 72)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = DeveloperIdentitySpec.DEVELOPER_NAME,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = DeveloperIdentitySpec.DEVELOPER_HANDLE,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = DeveloperIdentitySpec.DEVELOPER_LOCATION,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extra.surfaceTinted,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isId) {
                                "CUYA DAILY v${DeveloperIdentitySpec.APP_VERSION_DISPLAY} dibangun mandiri dengan prinsip Rp0, offline-first, bebas iklan, bebas pelacakan, dan menghormati data pribadi di perangkat Anda."
                            } else {
                                "CUYA DAILY v${DeveloperIdentitySpec.APP_VERSION_DISPLAY} is independently crafted with Rp0 access, offline-first intelligence, zero ads, zero tracking, and full respect for your device privacy."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Button(
                    onClick = {
                        openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_WEBSITE, isId, onShowNotice)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("dev_link_website"),
                ) {
                    Icon(developerSocialIcon("web"), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isId) "Kunjungi Portal Resmi Developer (itsmecuya.vercel.app)" else "Visit Official Developer Hub (itsmecuya.vercel.app)")
                }
            }
        }

        // Community & Social Channels
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(
                title = if (isId) "Komunitas & Kanal Resmi" else "Official Community & Channels",
                subtitle = if (isId) "Ikuti pembaruan, diskusi belajar, dan kontak pengembang." else "Follow updates, learning discussions, and developer contact.",
            )
            DeveloperActionLinkRow(
                icon = developerSocialIcon("wa"),
                title = if (isId) "Saluran WhatsApp Resmi" else "Official WhatsApp Channel",
                subtitle = "WhatsApp Broadcast & Update CUYA DAILY",
                badge = "Official",
                tag = "dev_link_wa_channel",
                onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_WHATSAPP_CHANNEL, isId, onShowNotice) },
            )
            DeveloperActionLinkRow(
                icon = developerSocialIcon("wa"),
                title = if (isId) "Komunitas WhatsApp" else "WhatsApp Community",
                subtitle = if (isId) "Diskusi & umpan balik pengguna" else "User discussions & peer sharing",
                tag = "dev_link_wa_community",
                onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_WHATSAPP_COMMUNITY, isId, onShowNotice) },
            )
            DeveloperActionLinkRow(
                icon = developerSocialIcon("wa"),
                title = if (isId) "Kontak Langsung Developer" else "Direct Developer Contact",
                subtitle = "WhatsApp (+62 817-2300-004)",
                tag = "dev_link_wa_contact",
                onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_WHATSAPP_CONTACT, isId, onShowNotice) },
            )
            DeveloperActionLinkRow(
                icon = developerSocialIcon("social"),
                title = "Instagram",
                subtitle = "@itsme.cuya",
                tag = "dev_link_instagram",
                onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_INSTAGRAM, isId, onShowNotice) },
            )
            DeveloperActionLinkRow(
                icon = developerSocialIcon("video"),
                title = "TikTok",
                subtitle = "@itsme.cuya",
                tag = "dev_link_tiktok",
                onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_TIKTOK, isId, onShowNotice) },
            )
            DeveloperActionLinkRow(
                icon = developerSocialIcon("video"),
                title = "YouTube",
                subtitle = "@ITSME-CUYA",
                tag = "dev_link_youtube",
                onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_YOUTUBE, isId, onShowNotice) },
            )
        }

        // 100% Optional Voluntary Support & Authentic QRIS
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth().testTag("dev_voluntary_support_section"),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isId) "Dukungan Sukarela (100% Opsional)" else "Voluntary Support (100% Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (isId) {
                            "Tanpa paywall & tanpa fitur terkunci: seluruh topik, Growth Loop, dan 38 Studio tetap gratis penuh (Rp0) baik dengan maupun tanpa dukungan."
                        } else {
                            "Zero paywalls & zero locked features: every lesson, Growth Loop, and all 38 Studios remain 100% free (Rp0) whether you support or not."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_TRAKTEER, isId, onShowNotice) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dev_link_trakteer"),
                    ) {
                        Text("Trakteer", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { openExternalDeveloperUrl(context, DeveloperIdentitySpec.URL_SAWERIA, isId, onShowNotice) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dev_link_saweria"),
                    ) {
                        Text("Saweria", maxLines = 1)
                    }
                }

                // Authentic unmodified QRIS frame (pure white quiet zone outside image, exact ContentScale.Fit)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { qrisFullScreenOpen = true }
                        .testTag("dev_qris_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (qrisPreviewBitmap != null) {
                            Image(
                                bitmap = qrisPreviewBitmap,
                                contentDescription = "Official QRIS ${DeveloperIdentitySpec.QRIS_MERCHANT_LABEL} NMID ${DeveloperIdentitySpec.QRIS_NMID}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1762f / 2480f)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        } else {
                            Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Black)
                        }
                        Text(
                            text = "${DeveloperIdentitySpec.QRIS_MERCHANT_LABEL} • NMID: ${DeveloperIdentitySpec.QRIS_NMID}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A),
                            textAlign = TextAlign.Center,
                        )
                        OutlinedButton(
                            onClick = { qrisFullScreenOpen = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("dev_qris_zoom_button"),
                        ) {
                            Icon(Icons.Outlined.ZoomIn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isId) "Perbesar QRIS untuk Scan Lebih Jelas" else "Expand QRIS for Clear Scanning")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    if (qrisFullScreenOpen) {
        val fullBitmap = remember(context) {
            decodeSampledDrawableBitmap(context, R.drawable.dev_cuya_qris, 1400)
        }
        Dialog(
            onDismissRequest = { qrisFullScreenOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("dev_qris_fullscreen_dialog"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "QRIS • ${DeveloperIdentitySpec.QRIS_MERCHANT_LABEL}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF0F172A),
                            )
                            Text(
                                text = "NMID: ${DeveloperIdentitySpec.QRIS_NMID}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF475569),
                            )
                        }
                        IconButton(
                            onClick = { qrisFullScreenOpen = false },
                            modifier = Modifier.size(48.dp).testTag("dev_qris_close_button"),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = state.strings.backCd, tint = Color(0xFF0F172A))
                        }
                    }
                    if (fullBitmap != null) {
                        Image(
                            bitmap = fullBitmap,
                            contentDescription = "Official Fullscreen QRIS ${DeveloperIdentitySpec.QRIS_MERCHANT_LABEL}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1762f / 2480f),
                        )
                    }
                }
            }
        }
    }
}
