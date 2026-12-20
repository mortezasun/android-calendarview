plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val calendarVersion = providers.gradleProperty("calendarVersion").getOrElse("3.2.0")

android {
    namespace = "consumer.android"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "consumer.android"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("com.github.mortezasun.android-calendarview:calendar-bom:$calendarVersion"))
    implementation("com.github.mortezasun.android-calendarview:library")
    implementation("com.github.mortezasun.android-calendarview:calendar-gregorian")
    implementation("com.github.mortezasun.android-calendarview:calendar-solarHijri-native")
    implementation("com.github.mortezasun.android-calendarview:calendar-chinese-compose")
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3")
}
