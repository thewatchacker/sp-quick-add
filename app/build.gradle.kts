import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// The public preview number of the travel copy (record D18), shown as 0.3.0-debug.N.
// Raise it for each preview build handed to anyone.
val travelPreview = 7
val releaseCode = 3

android {
    namespace = "io.github.thewatchacker.spquickadd"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.thewatchacker.spquickadd"
        minSdk = 34
        targetSdk = 36
        versionCode = releaseCode
        versionName = "0.3.0"
    }

    // Release signing comes only from the environment (the maintainer's local build
    // script sets these), so no key or password is ever in the repository.
    // Without them a release build is left unsigned.
    val releaseKey = System.getenv("SPQA_KEYSTORE")
    // The travel copy's own key (record D18; certificate SHA-256 4bd97747…d992), so
    // each travel build installs over the last. GitHub Actions writes it from the
    // repository's secrets; it is never committed. Without it a travel build falls back to the machine's debug key, and
    // the phone refuses it as an update.
    val travelKey = System.getenv("TRAVEL_KEYSTORE")
    signingConfigs {
        if (travelKey != null) {
            create("travel") {
                storeFile = file(travelKey)
                storePassword = System.getenv("TRAVEL_KEYSTORE_PASSWORD")
                keyAlias = "travel"
                keyPassword = System.getenv("TRAVEL_KEYSTORE_PASSWORD")
            }
        }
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
        // "SP Quick Add Debug": a test copy with its own package, so it installs next to
        // the real app and never touches it, for testing changes and public previews
        // before a release (`assembleTravel`, built in GitHub Actions). Its names,
        // launcher colour and long-press shortcuts, which must name this package, are
        // in src/travel/res. Not debuggable, since previews go to other people's phones.
        create("travel") {
            initWith(getByName("debug"))
            isDebuggable = false
            applicationIdSuffix = ".debug"
            // Each preview gets the next number, so testers can tell builds apart (shown
            // under About). Its version code rises with it (below), since a phone may not
            // replace an app with one of the same code.
            versionNameSuffix = "-debug.$travelPreview"
            if (travelKey != null) signingConfig = signingConfigs.getByName("travel")
        }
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

// The travel copy is a separate app, so its version codes needn't match the release's:
// release code x 100 + preview number (0.3.0-debug.7 is 307), always rising.
androidComponents {
    onVariants(selector().withBuildType("travel")) { variant ->
        variant.outputs.forEach { output ->
            output.versionCode.set(releaseCode * 100 + travelPreview)
        }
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
