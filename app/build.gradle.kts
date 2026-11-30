plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Keystore and password are supplied via CI secrets or a developer's local environment.
// Never commit a private key, a password or a password-bearing gradle.properties file.
val monolithKeystore = providers.environmentVariable("MONOLITH_KEYSTORE_FILE").orNull
    ?.takeIf { it.isNotBlank() }
val monolithSigningPassword = providers.environmentVariable("MONOLITH_KEY_PASSWORD").orNull
    ?.takeIf { it.isNotBlank() }

android {
    namespace = "dev.monolith.launcher"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.monolith.launcher"
        minSdk = 26
        targetSdk = 36
        versionCode = providers.environmentVariable("MONOLITH_VERSION_CODE").orNull
            ?.toIntOrNull()?.takeIf { it >= 4 } ?: 4
        versionName = providers.environmentVariable("MONOLITH_VERSION_NAME").orNull
            ?.takeIf { it.isNotBlank() } ?: providers.gradleProperty("monolithVersionName").get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    if (monolithKeystore != null && monolithSigningPassword != null) {
        signingConfigs {
            create("monolithRelease") {
                storeFile = file(monolithKeystore)
                storePassword = monolithSigningPassword
                keyAlias = "monolith"
                keyPassword = monolithSigningPassword
            }
        }
    }

    buildTypes {
        // A separately installable preview: never overwrite the owner's
        // permanently signed production launcher during visual QA.
        debug {
            applicationIdSuffix = ".preview"
            versionNameSuffix = "-preview"
        }
        release {
            isMinifyEnabled = false
            if (monolithKeystore != null && monolithSigningPassword != null) {
                signingConfig = signingConfigs.getByName("monolithRelease")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Robolectric unit tests need merged resources (manifest, drawables, strings).
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
    buildFeatures { compose = true }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.08.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.2")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    // Compose UI tests run as local unit tests under Robolectric; no emulator is needed.
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("org.robolectric:robolectric:4.15.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
