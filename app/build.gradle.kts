plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val releaseKeystorePath: String? = System.getenv("OPENLEARN_KEYSTORE")

android {
    namespace = "com.openlearn.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.openlearn.app"
        minSdk = 29
        targetSdk = 36
        versionCode = 4
        versionName = "1.2.1"

        // The app ships 64-bit ARM native code only. It contains no 32-bit libraries.
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    signingConfigs {
        if (!releaseKeystorePath.isNullOrBlank() && file(releaseKeystorePath).exists()) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = System.getenv("OPENLEARN_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("OPENLEARN_KEY_ALIAS")
                keyPassword = System.getenv("OPENLEARN_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            // R8 minification + resource shrinking: smaller APK, less memory and
            // faster startup — tuned for modest phones such as the Moto G24 Power.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (!releaseKeystorePath.isNullOrBlank() && file(releaseKeystorePath).exists()) {
                signingConfigs.getByName("release")
            } else {
                // Allows installing the release APK produced by CI without extra secrets.
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        // DEX is stored uncompressed by default on minSdk 28+; compressing it keeps
        // every APK well under 25 MB, which fits GitHub's 25 MB web-upload limit.
        dex {
            useLegacyPackaging = true
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.work.runtime.ktx)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
}
