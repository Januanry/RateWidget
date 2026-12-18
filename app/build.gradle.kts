plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.ratewidget"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.ratewidget"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation("androidx.work:work-runtime-ktx:2.12.0")
}
