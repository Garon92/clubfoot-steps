import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Release signing comes from one source, never a mix of the two:
// - environment variables CFS_KEYSTORE_* (release.yml, scripts/build-release.sh): the key of the APK on
//   GitHub. They win, so a keystore.properties left on the computer can never sign that APK with another
//   key, which could not be installed over the published versions;
// - otherwise keystore.properties (git-ignored, scripts/create-upload-keystore.sh): the Play upload key.
val signingFromEnv = System.getenv("CFS_KEYSTORE_FILE") != null
val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (!signingFromEnv && file.exists()) file.reader(Charsets.UTF_8).use { load(it) }
}

fun signingValue(key: String, env: String): String? =
    if (signingFromEnv) System.getenv(env) else keystoreProps.getProperty(key)

// versionCode = number of commits, so every build of main installs over the previous one
// (Google Play needs it to grow too). Never rewrite main's history: the count would drop.
// Builds outside a git checkout, or from a shallow clone, get a low number.
val commitCount: Int = runCatching {
    providers.exec {
        commandLine("git", "rev-list", "--count", "HEAD")
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim().toInt()
}.getOrDefault(1)

android {
    namespace = "app.clubfootsteps"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "app.clubfootsteps"
        minSdk = 26
        targetSdk = 36
        versionCode = commitCount
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            val storePath = signingValue("storeFile", "CFS_KEYSTORE_FILE")
            if (storePath != null) {
                storeFile = rootProject.file(storePath)
                storePassword = signingValue("storePassword", "CFS_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "CFS_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "CFS_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            val release = signingConfigs.getByName("release")
            if (release.storeFile != null) signingConfig = release
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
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

    androidResources {
        generateLocaleConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
