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
val hasProductionUploadSigning = uploadKeystoreFile != null &&
    uploadKeystoreFile.exists() &&
    uploadStorePassword.isNotEmpty() &&
    uploadKeyAlias.isNotEmpty() &&
    uploadKeyPassword.isNotEmpty()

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
