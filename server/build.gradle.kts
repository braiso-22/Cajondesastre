import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsPlugin
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsSetupTask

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
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.hikari)
    implementation(libs.mssql.jdbc)
    runtimeOnly(libs.azure.identity) // tokens de Entra ID para mssql-jdbc (managed identity / az login)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)
}

// ---------- Front de React (app/webApp) servido en /game ----------
val webAppDir = rootDir.resolve("app/webApp")

// npm del Node que descarga el plugin de Kotlin (tarea kotlinNodeJsSetup), no el del PATH: el daemon de Gradle
// (por ejemplo, arrancado desde el IDE) puede no tener nvm en el PATH, y en la terminal `npm` puede ser un alias.
val nodeJs = NodeJsPlugin.apply(project)
val nodeExecutable: Provider<String> = nodeJs.executable

/** Ejecuta `npm [args]` con el Node de Gradle, poniendo su `bin` delante en el PATH para los scripts (tsc, vite). */
fun Exec.npm(vararg args: String) {
    dependsOn(tasks.withType<NodeJsSetupTask>())
    workingDir = rootDir
    args(*args)
    val node = nodeExecutable // copia local: la lambda no puede capturar el script (configuration cache)
    doFirst {
        val nodeBin = File(node.get()).parentFile
        executable = nodeBin.resolve("npm").path
        environment("PATH", nodeBin.path + File.pathSeparator + System.getenv("PATH").orEmpty())
    }
}

val npmInstall = tasks.register<Exec>("npmInstall") {
    description = "Instala las dependencias npm del workspace (necesita la librería JS de sharedLogic)"
    dependsOn(":app:sharedLogic:jsBrowserDevelopmentLibraryDistribution")
    npm("install", "--no-audit", "--no-fund")
    inputs.file(rootDir.resolve("package.json"))
    inputs.file(webAppDir.resolve("package.json"))
}

val buildWebApp = tasks.register<Exec>("buildWebApp") {
    description = "Compila app/webApp con Vite en app/webApp/dist"
    dependsOn(npmInstall)
    npm("run", "build", "-w", "webApp")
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

kotlin {
    jvmToolchain(25)
}
