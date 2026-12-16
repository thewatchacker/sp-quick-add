import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.github.thewatchacker.spquickadd"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.thewatchacker.spquickadd"
        minSdk = 34
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    // Release signing comes only from the environment (the maintainer's local build
    // script sets these), so no key or password is ever in the repository.
    // Without them a release build is left unsigned.
    val releaseKey = System.getenv("SPQA_KEYSTORE")
    signingConfigs {
        if (releaseKey != null) {
            create("release") {
                storeFile = file(releaseKey)
                storePassword = System.getenv("SPQA_KEY_PASSWORD")
                keyAlias = "sp-quick-add"
                keyPassword = System.getenv("SPQA_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (releaseKey != null) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = false
    }

    // F-Droid rejects the encrypted dependency-info blob Google adds by default.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // Deliberately no runtime libraries: framework APIs only, so the app stays small and auditable.
    testImplementation("junit:junit:4.13.2")
}
