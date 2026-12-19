plugins {
    alias(libs.plugins.retailbanking.android.library)
    alias(libs.plugins.retailbanking.android.compose)
}

android {
    namespace = "com.amanjham.retailbanking.core.ui"
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:designsystem"))
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.fragment.ktx)
}
