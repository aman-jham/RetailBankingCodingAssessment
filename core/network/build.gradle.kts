plugins {
    alias(libs.plugins.retailbanking.android.library)
    alias(libs.plugins.retailbanking.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.amanjham.retailbanking.core.network"
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    api(project(":core:model"))
    api(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
}
