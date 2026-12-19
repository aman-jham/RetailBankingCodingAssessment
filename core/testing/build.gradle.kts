plugins {
    alias(libs.plugins.retailbanking.jvm.library)
}

// Fakes and test helpers shared by the tests of every module.
dependencies {
    api(project(":core:domain"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
