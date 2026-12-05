plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

val releaseKeyPath = System.getenv("RIFT_KEYSTORE_PATH")

android {
    namespace = "com.dom1402.rift"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.dom1402.rift"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0.0"
    }
    signingConfigs {
        if (!releaseKeyPath.isNullOrBlank()) {
            create("release") {
                storeFile = file(releaseKeyPath)
                storePassword = System.getenv("RIFT_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RIFT_KEY_ALIAS")
                keyPassword = System.getenv("RIFT_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (!releaseKeyPath.isNullOrBlank()) signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
