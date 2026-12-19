plugins {
    alias(libs.plugins.retailbanking.android.application)
    alias(libs.plugins.retailbanking.android.compose)
}

android {
    namespace = "com.amanjham.retailbanking"

    defaultConfig {
        applicationId = "com.amanjham.retailbanking"
        versionCode = 1
        versionName = "1.0.0"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
}
