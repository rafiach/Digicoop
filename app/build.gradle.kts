plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id ("com.google.devtools.ksp")
}

android {
    namespace = "com.madmad.kusir"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.madmad.kusir"
        minSdk = 27
        targetSdk = 36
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.navigation.runtime.ktx)
    implementation(libs.androidx.navigation.compose)

    var versi = "1.3.4"
    implementation ("androidx.camera:camera-core:$versi")
    implementation ("androidx.camera:camera-camera2:$versi")
    implementation ("androidx.camera:camera-lifecycle:$versi")
    implementation ("androidx.camera:camera-view:$versi")
    implementation ("androidx.camera:camera-extensions:$versi")
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation ("com.squareup.okhttp3:okhttp:4.10.0")
    implementation ("com.squareup.okhttp3:logging-interceptor:4.10.0")
    implementation ("androidx.compose.material:material-icons-extended")

    implementation ("org.tensorflow:tensorflow-lite-support:0.5.0")
    implementation ("org.tensorflow:tensorflow-lite-metadata:0.5.0")
    implementation ("org.tensorflow:tensorflow-lite-gpu:2.17.0")

    implementation ("androidx.compose.material:material-icons-core:1.7.8")

    var room = "2.8.3"
    implementation ("androidx.room:room-runtime:$room")
    ksp("androidx.room:room-compiler:$room")
    implementation ("androidx.room:room-ktx:$room")


//    implementation(androidx.camera)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.espresso.core)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}