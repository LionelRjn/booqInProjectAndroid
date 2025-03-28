
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    kotlin("plugin.serialization") version "2.1.10"
}

android {
    namespace = "fr.uge.booqin"
    compileSdk = 35

    defaultConfig {
        applicationId = "fr.uge.booqin"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    // For code bar recognition with the camera
    implementation(libs.mlkit)
    // serialize, de-serialize json
    implementation(libs.kotlinx.serialization.json)
    // HTTP client to make REST API calls
    implementation(libs.retrofit)
    // Integration between Retrofit and kotlinx.serialization
    implementation(libs.retrofit.kotlinx.serialization)
    // Underlying HTTP client used by Retrofit
    implementation(libs.okhttp)
    // Logs HTTP request and response details of Retrofit
    implementation(libs.okhttp.logging)
    // for testing sealed class Screen in BooqInNavigation
    implementation(kotlin("reflect"))
    // integration between CameraX and ML Kit library
    implementation(libs.androidx.camera.mlkit.vision)
    // Navigation framework for Jetpack Compose
    implementation(libs.androidx.navigation.compose)
    // CameraX components for camera functionality
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    // get permissions from user in Jetpack Compose
    implementation(libs.accompanist.permissions)
    // retrieve images from the user's phone storage
    implementation(libs.coil.compose) // For Jetpack Compose
    implementation(libs.coil.network.okhttp) // Uses OkHttp as the underlying image loader
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    // Stripe Android SDK
    implementation(libs.stripe.android)
    // Dot env
    implementation(libs.dotenv.kotlin)
    // More Material Icons
    implementation(libs.androidx.material.icons.extended)
    // Local Date Time deserialization (see : https://stackoverflow.com/questions/67305843/kotlinx-serialization-deserializing-dates)
    implementation(libs.kotlinx.datetime)
}