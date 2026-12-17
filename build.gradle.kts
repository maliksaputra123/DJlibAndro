// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.jvm) apply false
  alias(libs.plugins.compose.compiler) apply false
  alias(libs.plugins.kotlin.serialization) apply false
  alias(libs.plugins.ksp) apply false
}

// Register root-level delegating task for CI and developer convenience
tasks.register("validateSigningRelease") {
    group = "verification"
    description = "Validates release keystore configuration and fail-fast invariants"
    dependsOn(":app:validateReleaseSigning")
}