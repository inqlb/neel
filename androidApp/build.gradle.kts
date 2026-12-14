plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Release tags must be "v" + appVersion, and appVersionCode must follow it, so every release counts
// as newer to Android, Obtainium and the stores: 0.1.0 → 100, 1.2.3 → 10203 (release.yml checks
// both). Both are written out because F-Droid reads them from this file to find new releases.
val appVersion = "0.1.2"
val appVersionCode = 102

android {
    namespace = "app.neel"
    compileSdk = 37

    defaultConfig {
        applicationId = "in.swsn.neel"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersion
        // Only the CPUs Android 8+ phones have. JNA (via libsodium) also ships armeabi and mips, which
        // F-Droid flags as an APK whose ABIs carry different libraries.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64") }
    }

    // The release key comes from the environment (CI secrets), never from the repo. The same key
    // signs the GitHub and Google Play builds (and F-Droid's, if its build is reproducible), so
    // each can update the others (#118).
    val keystore = System.getenv("NEEL_KEYSTORE")
    signingConfigs {
        create("release") {
            keystore?.let { storeFile = file(it) }
            storePassword = System.getenv("NEEL_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("NEEL_KEY_ALIAS")
            keyPassword = System.getenv("NEEL_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            if (keystore != null) signingConfig = signingConfigs.getByName("release")
            // F-Droid ships our signed APK only if its build from the tag matches ours byte for byte
            // (#144): leave out the git details, which depend on how the source was checked out.
            vcsInfo.include = false
        }
    }
    // A block in the signature encrypted for Google Play, which F-Droid rejects as a binary blob.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core)
    implementation(libs.compose.ui)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)
    implementation(libs.zxing.cpp)
}
