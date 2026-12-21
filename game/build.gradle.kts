plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    jvmToolchain(25)
    jvm()
    js {
        browser()
    }
    compilerOptions {
        freeCompilerArgs.add("-Xfull-value-classes")
    }
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
