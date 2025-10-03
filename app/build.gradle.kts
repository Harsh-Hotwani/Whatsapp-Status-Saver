plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.wastatussaver.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.wastatussaver.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 5
        versionName = "1.5"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true
    }


    // This block customizes APK name
    applicationVariants.all {
        outputs.all {
            val appName = "WAStatusSaver" // your custom name

            if (this is com.android.build.gradle.internal.api.ApkVariantOutputImpl) {
                this.outputFileName = "${appName}.apk"
            }
        }
    }

}

dependencies {

    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation(group = "commons-io", name = "commons-io", version = "2.6")
    implementation("com.anggrayudi:storage:0.5.3")
    implementation("com.lazygeniouz:documentfile_compat:0.8")
    implementation("com.github.bumptech.glide:glide:4.12.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.12.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("com.google.android.gms:play-services-ads:23.5.0")
    implementation("com.jsibbold:zoomage:1.3.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("com.google.android.exoplayer:exoplayer:2.19.1")
    implementation("com.airbnb.android:lottie:6.1.0")
}