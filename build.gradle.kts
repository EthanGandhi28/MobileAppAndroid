// Root-level build.gradle.kts

plugins {
    alias(libs.plugins.android.application) apply false // ✅ DO NOT apply here
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
