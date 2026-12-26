plugins {
    alias(libs.plugins.currenzy.jvm.library)
    alias(libs.plugins.currenzy.hilt)
}

dependencies {
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}