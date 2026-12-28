plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.yoderman.yodervolume"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.yoderman.yodervolume"
        minSdk = 28
        targetSdk = 28
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionName = "0.1.${System.getenv("GITHUB_RUN_NUMBER") ?: "0"}"
    }

    // Released APKs are signed after the build, by ci/sign.sh: see the README.
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // targetSdk 28 matches the head unit's Android 9; this is not a Play Store app.
    lint {
        disable += "ExpiredTargetSdkVersion"
    }
}

dependencies {
    compileOnly(project(":stubs"))
    testImplementation("junit:junit:4.13.2")
}
