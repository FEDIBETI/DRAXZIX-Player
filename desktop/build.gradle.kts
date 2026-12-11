plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)

    // JavaFX ships its Windows media runtime with the application.
    // Users do not need a separate VLC installation.
    val javafxVersion = "21.0.6"
    implementation("org.openjfx:javafx-controls:$javafxVersion:win")
    implementation("org.openjfx:javafx-media:$javafxVersion:win")
    implementation("org.openjfx:javafx-swing:$javafxVersion:win")
}

compose.desktop {
    application {
        mainClass = "com.draxzix.desktop.MainKt"
        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe)
            packageName = "DRAXZIX Player"
            packageVersion = "1.1.0"
            description = "DRAXZIX Player for Windows"
            vendor = "FEDIBETI"
        }
    }
}
