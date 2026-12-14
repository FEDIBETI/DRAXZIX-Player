plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.draxzix.player"
    compileSdk = 35

    defaultConfig {
        // V1.2.0 starts a new Android package identity because the V1.1.0
        // APK was signed with an ephemeral CI debug key that cannot be reused.
        // Keeping a distinct ID lets users install V1.2.0 beside V1.1.0
        // without uninstalling the stable app or losing its local data.
        applicationId = "com.draxzix.player.android"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "1.2.0-dev"
    }

    buildTypes {
        getByName("release") {
            // Release compilation validation only. Permanent release signing
            // will be configured separately using protected CI secrets.
            isMinifyEnabled = false
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
