import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
}

val calendarVersion = providers.gradleProperty("calendarVersion").getOrElse("3.2.0")

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        nodejs()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation("com.github.mortezasun.android-calendarview:calendar-chinese-native:$calendarVersion")
        }
        wasmJsTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
