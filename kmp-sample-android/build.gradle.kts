import com.android.build.api.dsl.ApplicationExtension

plugins {
    alias(libs.plugins.android.application)
}

// Debug host for the KMP sample library. The launcher activity comes from :kmp-sample, so this
// module needs only an application id and a manifest to turn the shared sample into an APK.
extensions.configure<ApplicationExtension> {
    namespace = "com.develotter.calendarview.kmpsample.android"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
    defaultConfig {
        applicationId = "com.develotter.calendarview.kmpsample"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":kmp-sample"))
}
