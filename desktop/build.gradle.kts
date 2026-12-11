plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("uk.co.caprica:vlcj:4.8.3")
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
