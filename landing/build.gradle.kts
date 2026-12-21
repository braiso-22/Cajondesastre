plugins {
    alias(libs.plugins.kotlinJvm)
}

group = "com.braiso_22.cajondesastre"
version = "1.0.0"

dependencies {
    api(libs.ktor.serverCore)
    implementation(libs.ktor.serverHtmlBuilder)
    implementation(libs.ktor.serverPartialContent)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)
}

kotlin {
    jvmToolchain(25)
}
