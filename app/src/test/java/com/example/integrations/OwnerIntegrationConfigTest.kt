package com.example.integrations

import com.example.updates.PublisherSigningHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.util.Base64

class OwnerIntegrationConfigTest {

    @Test
    fun googleWebClientId_rejectsEmptyPlaceholdersAndMalformedFormats() {
        assertEquals(ConfigFieldStatus.UNCONFIGURED, OwnerIntegrationConfig.validateGoogleWebClientId("").status)
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateGoogleWebClientId("YOUR_CLIENT_ID.apps.googleusercontent.com").status,
        )
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateGoogleWebClientId("not-a-google-client-id").status,
        )
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateGoogleWebClientId("12345 apps.googleusercontent.com").status,
        )
        val valid = OwnerIntegrationConfig.validateGoogleWebClientId("1234567890-abc123def.apps.googleusercontent.com")
        assertEquals(ConfigFieldStatus.VALID, valid.status)
        assertTrue(valid.sanitizedPreview.contains("…"))
    }

    @Test
    fun cdnManifestUrl_enforcesPublicHttpsAndRejectsPlaceholders() {
        assertEquals(ConfigFieldStatus.UNCONFIGURED, OwnerIntegrationConfig.validateCdnManifestUrl("   ").status)
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateCdnManifestUrl("http://cdn.cuyadaily.org/manifest.json").status,
        )
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateCdnManifestUrl("https://127.0.0.1/manifest.json").status,
        )
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateCdnManifestUrl("https://placeholder-cdn.cuya.id/manifest.json").status,
        )
        assertEquals(
            ConfigFieldStatus.VALID,
            OwnerIntegrationConfig.validateCdnManifestUrl("https://cdn.cuyadaily.org/v1/manifest.json").status,
        )
    }

    @Test
    fun trustedPublisherKey_validatesRealEcdsaP256AndRejectsPlaceholdersOrWrongCurves() {
        assertEquals(
            ConfigFieldStatus.UNCONFIGURED,
            OwnerIntegrationConfig.validateTrustedPublisherKey("", "").status,
        )
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateTrustedPublisherKey("cuya_pub_01", "").status,
        )
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateTrustedPublisherKey("cuya_pub_01", "not-valid-base64").status,
        )

        // Wrong EC curve (P-384 instead of P-256) must be rejected fail-closed
        val p384 = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp384r1"))
        }.generateKeyPair()
        val p384B64 = Base64.getEncoder().encodeToString(p384.public.encoded)
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateTrustedPublisherKey("cuya_pub_384", p384B64).status,
        )

        // Real ECDSA P-256 X.509 public key succeeds
        val p256 = PublisherSigningHelper.generateEcdsaP256KeyPair()
        val p256B64 = PublisherSigningHelper.exportPublicKeyBase64(p256)
        val ok = OwnerIntegrationConfig.validateTrustedPublisherKey("cuya_pub_2026_01", p256B64)
        assertEquals(ConfigFieldStatus.VALID, ok.status)
        assertEquals("cuya_pub_2026_01", ok.sanitizedPreview)
    }

    @Test
    fun auditSummary_aggregatesAllFieldsWithoutLeakingSecrets() {
        val report = OwnerIntegrationConfig.audit(
            googleWebClientId = "",
            cdnManifestUrl = "https://updates.cuyadaily.id/manifest.json",
            trustedPubKeyId = "",
            trustedPubKeyB64 = "",
            hasProductionUploadSigning = false,
            appReleaseManifestUrl = "https://itsme-cuya-hub.vercel.app/releases/app-release-manifest.json",
        )
        assertEquals(ConfigFieldStatus.UNCONFIGURED, report.googleWebClientId.status)
        assertEquals(ConfigFieldStatus.VALID, report.cdnManifestUrl.status)
        assertEquals(ConfigFieldStatus.UNCONFIGURED, report.trustedPublisherKey.status)
        assertEquals(ConfigFieldStatus.VALID, report.appReleaseManifestUrl.status)
        assertFalse(report.hasProductionUploadSigning)

        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateAppReleaseManifestUrl("http://itsme-cuya-hub.vercel.app/manifest.json").status,
        )
        assertEquals(
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
            OwnerIntegrationConfig.validateAppReleaseManifestUrl("https://placeholder.example.org/manifest.json").status,
        )
    }
}
