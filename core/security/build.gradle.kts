plugins {
    alias(libs.plugins.retailbanking.android.library)
    alias(libs.plugins.retailbanking.hilt)
}

android {
    namespace = "com.amanjham.retailbanking.core.security"
}

dependencies {
    api(project(":core:domain"))
    implementation(libs.androidx.core.ktx)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
}
