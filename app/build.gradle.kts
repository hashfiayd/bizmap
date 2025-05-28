plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.se"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.se"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}


dependencies {

    implementation(libs.androidx.recyclerview)

    // Google Places API for location search
    implementation(libs.places)

    implementation(libs.material) // Material Design (can be used for XML and Compose)

    // Core AndroidX dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.appcompat) // Only included once
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.transition)

    // Material3 for XML Layouts (not Compose)
    implementation(libs.androidx.material3) // Material3 dependency (for XML)

    // Jetpack Compose dependencies
    implementation(platform(libs.androidx.compose.bom)) // Compose BOM
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3) // Material3 for Compose
    implementation(libs.androidx.coordinatorlayout)
    implementation(libs.play.services.maps)
    implementation(libs.androidx.preference)
    implementation(libs.firebase.auth.ktx)
    implementation(libs.firebase.database)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore) // Maps support for Compose

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.gson)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.ksp)
    implementation(libs.android.maps.utils.v230)
    implementation(libs.android.maps.utils.v230)
    implementation(libs.android.maps.utils.v230)

    // Test dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)

    // Debugging dependencies (optional, for XML-based UI and Compose)
    debugImplementation(libs.androidx.ui.tooling) // Optional: Can be removed
    debugImplementation(libs.androidx.ui.test.manifest) // Optional: Can be removed

    // Vico dependencies
    implementation(libs.vico.compose.m3)
    implementation(libs.vico.views)

    implementation(libs.tensorflow.lite.v290)
    implementation(libs.tensorflow.lite.support.v042)
    implementation(libs.tensorflow.lite.metadata)
    implementation(libs.tensorflow.lite.task.text.v042)
    implementation(libs.androidx.security.crypto)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)
}