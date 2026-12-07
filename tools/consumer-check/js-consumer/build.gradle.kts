plugins {
    kotlin("multiplatform")
}

val calendarVersion = providers.gradleProperty("calendarVersion").getOrElse("3.1.1")

kotlin {
    js {
        nodejs()
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation("com.github.mortezasun.android-calendarview:calendar-chinese-native:$calendarVersion")
        }
    }
}
