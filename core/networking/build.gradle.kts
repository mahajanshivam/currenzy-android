import java.util.Properties

plugins {
    alias(libs.plugins.currenzy.android.library)
    alias(libs.plugins.currenzy.hilt)
    alias(libs.plugins.kotlin.serialization)
}

val OPEN_EXCHANGE_RATES_APP_ID = "OPEN_EXCHANGE_RATES_APP_ID"
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}
val openExchangeRatesAppId: String = localProperties.getProperty(OPEN_EXCHANGE_RATES_APP_ID)
    ?: providers.environmentVariable(OPEN_EXCHANGE_RATES_APP_ID).orNull
    ?: ""

android {
    namespace = "com.shivam.core.networking"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "BASE_URL", "\"https://openexchangerates.org/api/\"")
        buildConfigField("String", "APP_ID", "\"$openExchangeRatesAppId\"")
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