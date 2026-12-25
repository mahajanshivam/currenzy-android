plugins {
    alias(libs.plugins.currenzy.android.library)
    alias(libs.plugins.currenzy.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.shivam.core.networking"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Replace with your currency API base URL (must end with '/')
        buildConfigField("String", "BASE_URL", "\"https://api.currenzy.example/\"")
    }
}

dependencies {
    api(libs.retrofit.core)

    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit.kotlin.serialization)

    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)

    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}