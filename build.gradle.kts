// Top-level build file. AGP 9 has built-in Kotlin, so there is no Kotlin plugin here.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
}
