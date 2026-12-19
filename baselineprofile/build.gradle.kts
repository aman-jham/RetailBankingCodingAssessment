plugins {
    alias(libs.plugins.android.test)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.amanjham.retailbanking.baselineprofile"
    compileSdk = 36

    defaultConfig {
        minSdk = 28
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    targetProjectPath = ":app"

    // Same flavours as the app, so each app variant has a matching one here to record against.
    flavorDimensions += "environment"
    productFlavors {
        create("dev") { dimension = "environment" }
        create("prod") { dimension = "environment" }
    }

    testOptions.managedDevices.allDevices {
        create<com.android.build.api.dsl.ManagedVirtualDevice>("pixel6Api34") {
            device = "Pixel 6"
            apiLevel = 34
            systemImageSource = "aosp"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

baselineProfile {
    // Generated on a Gradle-managed emulator so the result does not depend on whatever
    // device happens to be plugged in.
    managedDevices += "pixel6Api34"
    useConnectedDevices = false
}

// Tells the tests which app they are driving: the application id differs per flavour.
androidComponents {
    onVariants { variant ->
        val artifactsLoader = variant.artifacts.getBuiltArtifactsLoader()
        variant.instrumentationRunnerArguments.put(
            "targetAppId",
            variant.testedApks.map { artifactsLoader.load(it)?.applicationId.orEmpty() },
        )
    }
}

dependencies {
    implementation(libs.androidx.test.junit)
    implementation(libs.uiautomator)
    implementation(libs.benchmark.macro.junit4)
}

// Recording a profile starts an emulator, so those tasks are skipped in ordinary builds
// (./gradlew build) and only run when a profile or benchmark task is asked for by name.
val recordingRequested = gradle.startParameter.taskNames.any { requested ->
    listOf("BaselineProfile", "Benchmark", "pixel6Api34").any { requested.contains(it, ignoreCase = true) }
}
tasks.configureEach {
    if (name.startsWith("pixel6Api34") || name.startsWith("collect")) enabled = recordingRequested
}
