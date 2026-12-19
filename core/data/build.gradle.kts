plugins {
    alias(libs.plugins.retailbanking.android.library)
    alias(libs.plugins.retailbanking.hilt)
}

android {
    namespace = "com.amanjham.retailbanking.core.data"
}

dependencies {
    api(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(libs.kotlinx.serialization.json)

    testImplementation(project(":core:testing"))
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.retrofit.kotlinx.serialization)
    testImplementation(libs.okhttp)
}
