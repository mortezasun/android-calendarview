import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

kotlin {
    android {
        namespace = "com.develotter.calendarview.glance"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 27
        androidResources.enable = true
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":library"))
        }
        androidMain.dependencies {
            api(libs.androidx.glance.appwidget)
            api(libs.androidx.glance.material3)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
        }
    }
}
