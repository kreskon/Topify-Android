// Generates the app's Baseline Profile and Startup Profile (see BaselineProfileGenerator). Nothing
// here ships: the module only drives the app on a device and writes the profiles into
// androidApp/src/release/generated/baselineProfiles, which are committed and compiled into every
// release build by AGP. Regenerate on the attached device (an emulator, or a phone that is rooted
// or runs Android 13 or newer):
//   ./gradlew :androidApp:generateBaselineProfile
// Not on a phone with Topify on it: a debug-signed Topify is updated in place, so the journeys
// search and play under its YouTube account (watch history), and the run uninstalls the app
// afterwards, data included. A Topify signed with the release key just fails to install.
plugins {
    alias(libs.plugins.android.test)
    alias(libs.plugins.baselineprofile)
}

kotlin {
    jvmToolchain(21)
}

android {
    namespace = "com.kreskon.topify.baselineprofile"
    compileSdk = 37

    defaultConfig {
        // Baseline Profiles can only be captured from Android 9.
        minSdk = 28
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":androidApp"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(libs.androidx.junit)
    implementation(libs.uiautomator)
    implementation(libs.benchmark.macro.junit4)
}
