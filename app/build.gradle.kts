plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.colortuner.statusbar"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.colortuner.statusbar"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    // 配置使用 debug 签名
    signingConfigs {
        getByName("debug") {
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // 强制 release 使用 debug 签名
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    compileOnly("io.github.libxposed:api:102.0.0")
}
