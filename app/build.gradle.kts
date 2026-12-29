plugins {
    id("com.android.application")
}

android {
    buildFeatures{
        viewBinding = true
    }

    namespace = "per.example.kisilerapplication_ornek"
    compileSdk = 36

    defaultConfig {
        applicationId = "per.example.kisilerapplication_ornek"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.4.0")

    // Retrofit ve Gson
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.google.code.gson:gson:2.15.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // Volley
    implementation("com.android.volley:volley:1.2.1")

    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}