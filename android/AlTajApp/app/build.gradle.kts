plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.altajnet.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.altajnet.app"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0.0"
    }

    sourceSets["main"].assets.srcDir("../../../extracted/altaj-source/AL-TAJ.NET")
}

dependencies { }
