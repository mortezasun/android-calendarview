plugins {
    kotlin("jvm")
    application
}

val calendarVersion = providers.gradleProperty("calendarVersion").getOrElse("3.1.1")

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

application {
    mainClass.set("consumer.DesktopMainKt")
}

dependencies {
    implementation(platform("com.github.mortezasun.android-calendarview:calendar-bom:$calendarVersion"))
    implementation("com.github.mortezasun.android-calendarview:calendar-gregorian")
}
