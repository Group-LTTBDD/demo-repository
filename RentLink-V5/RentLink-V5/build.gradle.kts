buildscript {
    dependencies {
        // AGP 9 mặc định dùng Kotlin 2.2.x; Firebase Auth 25 cần Kotlin 2.4.0 -> ép lên 2.4.0
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.0")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.gms.google-services") version "4.4.4" apply false
}
