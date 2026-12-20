plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// Optional: redirect build outputs to an ASCII-only path on Windows machines
// whose project path contains non-ASCII characters. CI does not set this.
val externalBuildDir = System.getenv("OPENLEARN_BUILD_DIR")
if (!externalBuildDir.isNullOrBlank()) {
    allprojects {
        layout.buildDirectory.set(file("$externalBuildDir/${project.name}"))
    }
}
