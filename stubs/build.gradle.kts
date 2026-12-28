// Stand-ins for Android classes hidden from the SDK. Compiled against, never put in the APK.
plugins {
    id("com.android.library")
}

android {
    namespace = "io.github.yoderman.yodervolume.stubs"
    compileSdk = 36

    defaultConfig {
        minSdk = 28
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
