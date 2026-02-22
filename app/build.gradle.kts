plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.nyprograms"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.nyprograms"
        minSdk = 26
        targetSdk = 36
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
    // Web Scraping
    implementation("org.jsoup:jsoup:1.15.4")
    // Background Tasks
    implementation("androidx.work:work-runtime-ktx:2.8.1")
    // UI - RecyclerView for the list
    implementation("androidx.recyclerview:recyclerview:1.3.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
