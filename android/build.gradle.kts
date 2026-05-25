// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false
    // PATCH NOTE: added kotlin-android (was missing).
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
