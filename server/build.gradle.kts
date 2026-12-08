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

// ---------- Front de React (app/webApp) servido en /game ----------
val webAppDir = rootDir.resolve("app/webApp")

val npmInstall by tasks.registering(Exec::class) {
    description = "Instala las dependencias npm del workspace (necesita la librería JS de sharedLogic)"
    dependsOn(":app:sharedLogic:jsBrowserDevelopmentLibraryDistribution")
    workingDir = rootDir
    commandLine("npm", "install", "--no-audit", "--no-fund")
    inputs.file(rootDir.resolve("package.json"))
    inputs.file(webAppDir.resolve("package.json"))
}

val buildWebApp by tasks.registering(Exec::class) {
    description = "Compila app/webApp con Vite en app/webApp/dist"
    dependsOn(npmInstall)
    workingDir = rootDir
    commandLine("npm", "run", "build", "-w", "webApp")
    inputs.dir(webAppDir.resolve("src"))
    inputs.files(
        webAppDir.resolve("index.html"),
        webAppDir.resolve("vite.config.ts"),
        webAppDir.resolve("package.json"),
        webAppDir.resolve("tsconfig.json"),
    )
    inputs.dir(rootDir.resolve("app/sharedLogic/build/dist/js/developmentLibrary"))
    outputs.dir(webAppDir.resolve("dist"))
}

tasks.processResources {
    from(buildWebApp) { into("webapp") }
}
