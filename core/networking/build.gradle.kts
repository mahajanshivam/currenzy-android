plugins {
    alias(libs.plugins.currenzy.android.library)
    alias(libs.plugins.currenzy.hilt)
}

android {
    namespace = "com.shivam.core.networking"
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}