plugins {
    alias(libs.plugins.currenzy.android.library)
    alias(libs.plugins.currenzy.hilt)
}

android {
    namespace = "com.currenzy.database"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
