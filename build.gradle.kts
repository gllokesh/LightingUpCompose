buildscript {
    dependencies {
        // AGP 9 compiles Kotlin itself; this keeps its compiler on the same version as the Compose plugin.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
