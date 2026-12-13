package com.example.visuals

import com.example.knowledge.sha256Hex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DeveloperIdentityTest {

    @Test
    fun developerIdentitySpec_preservesExactMetadataNineUrlsAndQrisDetails() {
        assertEquals("SURYA ALFARIZKY", DeveloperIdentitySpec.DEVELOPER_NAME)
        assertEquals("@ITSME.CUYA", DeveloperIdentitySpec.DEVELOPER_HANDLE)
        assertEquals("Bandar Lampung, Indonesia", DeveloperIdentitySpec.DEVELOPER_LOCATION)
        assertEquals("1.8.0", DeveloperIdentitySpec.APP_VERSION_DISPLAY)

        assertEquals("PapSky`", DeveloperIdentitySpec.QRIS_MERCHANT_LABEL)
        assertEquals("ID1022193763185", DeveloperIdentitySpec.QRIS_NMID)

        val expectedUrls = listOf(
            "https://itsmecuya.vercel.app/",
            "https://whatsapp.com/channel/0029Vb9lh6PC6Zvq7Mq3H40d",
            "https://chat.whatsapp.com/JPFnTYtMgWk3ZTT5zk7q7d?s=cl&p=a&iam=2",
            "https://wa.me/628172300004",
            "https://www.instagram.com/itsme.cuya/",
            "https://www.tiktok.com/@itsme.cuya",
            "https://www.youtube.com/@ITSME-CUYA",
            "https://trakteer.id/itsme.cuya",
            "https://saweria.co/halocuya",
        )
        assertEquals(9, DeveloperIdentitySpec.ALL_VERIFIED_URLS.size)
        assertEquals(expectedUrls, DeveloperIdentitySpec.ALL_VERIFIED_URLS)
        assertTrue(DeveloperIdentitySpec.ALL_VERIFIED_URLS.all { it.startsWith("https://") })
    }

    @Test
    fun importedDeveloperDrawables_matchAuthenticSha256ByteForByte() {
        val logoFile = listOf(
            File("src/main/res/drawable/dev_cuya_logo.png"),
            File("app/src/main/res/drawable/dev_cuya_logo.png"),
        ).firstOrNull { it.exists() } ?: error("dev_cuya_logo.png missing from drawable resources")

        val qrisFile = listOf(
            File("src/main/res/drawable/dev_cuya_qris.jpg"),
            File("app/src/main/res/drawable/dev_cuya_qris.jpg"),
        ).firstOrNull { it.exists() } ?: error("dev_cuya_qris.jpg missing from drawable resources")

        assertEquals(DeveloperIdentitySpec.LOGO_SHA256_HEX, sha256Hex(logoFile.readBytes()))
        assertEquals(DeveloperIdentitySpec.QRIS_SHA256_HEX, sha256Hex(qrisFile.readBytes()))
    }
}
