import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

fun readOwnerConfig(name: String): String {
    val fromGradle = providers.gradleProperty(name).orNull?.trim()
    if (!fromGradle.isNullOrEmpty()) return fromGradle
    val fromEnv = System.getenv(name)?.trim()
    if (!fromEnv.isNullOrEmpty()) return fromEnv
    val localPropsFile = rootProject.file("owner-integration.properties")
    if (localPropsFile.exists()) {
        val props = Properties().apply { localPropsFile.inputStream().use(::load) }
        val fromFile = props.getProperty(name)?.trim()
        if (!fromFile.isNullOrEmpty()) return fromFile
    }
    return ""
}

fun escapeBuildConfigString(raw: String): String =
    "\"" + raw.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val uploadStoreFilePath = readOwnerConfig("CUYA_UPLOAD_STORE_FILE")
val uploadStorePassword = readOwnerConfig("CUYA_UPLOAD_STORE_PASSWORD")
val uploadKeyAlias = readOwnerConfig("CUYA_UPLOAD_KEY_ALIAS")
val uploadKeyPassword = readOwnerConfig("CUYA_UPLOAD_KEY_PASSWORD")
val uploadKeystoreFile = uploadStoreFilePath.takeIf { it.isNotEmpty() }?.let { file(it) }
val anyUploadConfigProvided = listOf(
    uploadStoreFilePath,
    uploadStorePassword,
    uploadKeyAlias,
    uploadKeyPassword,
).any { it.isNotEmpty() }
val uploadKeystoreInsideRepo = uploadKeystoreFile?.let { candidate ->
    runCatching {
        val repoPath = rootProject.projectDir.toPath().toAbsolutePath().normalize()
        val keyPath = candidate.toPath().toAbsolutePath().normalize()
        keyPath.startsWith(repoPath)
    }.getOrDefault(false)
} ?: false
val hasProductionUploadSigning = uploadKeystoreFile != null &&
    uploadKeystoreFile.exists() &&
    uploadKeystoreFile.isFile &&
    uploadStorePassword.isNotEmpty() &&
    uploadKeyAlias.isNotEmpty() &&
    uploadKeyPassword.isNotEmpty()
val requireReleaseSigning = readOwnerConfig("CUYA_REQUIRE_RELEASE_SIGNING").equals("true", ignoreCase = true)

if (anyUploadConfigProvided && !hasProductionUploadSigning) {
    logger.warn(
        "CUYA_UPLOAD_* is partially configured or the keystore file does not exist on disk. " +
            "Falling back to debugConfig for local sandbox verification builds only.",
    )
}
if (uploadKeystoreInsideRepo) {
    logger.warn(
        "SECURITY WARNING: CUYA_UPLOAD_STORE_FILE resolves inside the repository directory. " +
            "Move your release keystore outside tracked project directories.",
    )
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.cuyadaily.qxrptk"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "GOOGLE_WEB_CLIENT_ID",
            escapeBuildConfigString(readOwnerConfig("CUYA_GOOGLE_WEB_CLIENT_ID")),
        )
        buildConfigField(
            "String",
            "CDN_MANIFEST_URL",
            escapeBuildConfigString(readOwnerConfig("CUYA_CDN_MANIFEST_URL")),
        )
        buildConfigField(
            "String",
            "TRUSTED_PUB_KEY_ID",
            escapeBuildConfigString(readOwnerConfig("CUYA_TRUSTED_PUB_KEY_ID")),
        )
        buildConfigField(
            "String",
            "TRUSTED_PUB_KEY_B64",
            escapeBuildConfigString(readOwnerConfig("CUYA_TRUSTED_PUB_KEY_B64")),
        )
        buildConfigField(
            "boolean",
            "HAS_PRODUCTION_UPLOAD_SIGNING",
            hasProductionUploadSigning.toString(),
        )
        buildConfigField(
            "String",
            "APP_RELEASE_MANIFEST_URL",
            escapeBuildConfigString(readOwnerConfig("CUYA_APP_RELEASE_MANIFEST_URL")),
        )
        buildConfigField(
            "String",
            "SIGNING_MODE_LABEL",
            escapeBuildConfigString(
                if (hasProductionUploadSigning) "uploadRelease" else "debugConfig_sandbox",
            ),
        )
    }

    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        if (hasProductionUploadSigning) {
            create("uploadRelease") {
                storeFile = uploadKeystoreFile
                storePassword = uploadStorePassword
                keyAlias = uploadKeyAlias
                keyPassword = uploadKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = if (hasProductionUploadSigning) {
                signingConfigs.getByName("uploadRelease")
            } else {
                signingConfigs.getByName("debugConfig")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.google.identity.googleid)
    implementation(libs.google.play.services.auth)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

gradle.taskGraph.whenReady {
    if (requireReleaseSigning) {
        val executingReleasePackaging = allTasks.any { task ->
            task.project == project && task.name in setOf(
                "assembleRelease",
                "packageRelease",
                "bundleRelease",
                "packageReleaseBundle",
            )
        }
        if (executingReleasePackaging) {
            if (!hasProductionUploadSigning) {
                throw GradleException(
                    "CUYA_REQUIRE_RELEASE_SIGNING=true: Official CUYA_UPLOAD_* release keystore " +
                        "properties are missing or keystore file was not found on disk. " +
                        "Never distribute a debugConfig-signed APK as an official release.",
                )
            }
            if (uploadKeystoreInsideRepo) {
                throw GradleException(
                    "CUYA_REQUIRE_RELEASE_SIGNING=true: CUYA_UPLOAD_STORE_FILE must reside " +
                        "outside the tracked repository directory.",
                )
            }
        }
    }
}

tasks.register("verifyIndependentReleaseReadiness") {
    group = "verification"
    description = "Audits independent APK release signing and non-secret owner BuildConfig readiness."
    doLast {
        val webClientConfigured = readOwnerConfig("CUYA_GOOGLE_WEB_CLIENT_ID").isNotEmpty()
        val pubKeyConfigured = readOwnerConfig("CUYA_TRUSTED_PUB_KEY_ID").isNotEmpty() &&
            readOwnerConfig("CUYA_TRUSTED_PUB_KEY_B64").isNotEmpty()
        val appManifestConfigured = readOwnerConfig("CUYA_APP_RELEASE_MANIFEST_URL").isNotEmpty()
        val cdnManifestConfigured = readOwnerConfig("CUYA_CDN_MANIFEST_URL").isNotEmpty()

        println("CUYA DAILY Independent Release Readiness:")
        println("  applicationId                = com.aistudio.cuyadaily.qxrptk")
        println("  versionName / versionCode    = 1.0.0 / 1 (minSdk=24, targetSdk=36)")
        println("  hasProductionUploadSigning   = $hasProductionUploadSigning (mode=${if (hasProductionUploadSigning) "uploadRelease" else "debugConfig_sandbox"})")
        println("  uploadKeystoreInsideRepo     = $uploadKeystoreInsideRepo")
        println("  requireReleaseSigningFlag    = $requireReleaseSigning")
        println("  googleWebClientConfigured    = $webClientConfigured")
        println("  trustedPubKeyConfigured      = $pubKeyConfigured")
        println("  appReleaseManifestConfigured = $appManifestConfigured")
        println("  cdnManifestConfigured        = $cdnManifestConfigured")
    }
}

