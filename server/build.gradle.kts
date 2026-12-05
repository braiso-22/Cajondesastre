plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
}

group = "com.braiso_22.cajondesastre"
version = "1.0.0"
application {
    mainClass = "com.braiso_22.cajondesastre.ApplicationKt"
}

dependencies {
    api(project(":core"))
    implementation(project(":landing"))
    implementation(libs.logback)
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)
}
