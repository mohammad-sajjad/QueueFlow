plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.portfolio.queueflow"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.portfolio.queueflow"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions {
        jvmTarget = "17"
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}
kapt {
    correctErrorTypes = true
    arguments { arg("room.schemaLocation", "$projectDir/schemas") }
}
dependencies {
    implementation(libs.compose.ui); implementation(libs.compose.preview); implementation(libs.material3)
    implementation(libs.activity.compose); implementation(libs.navigation.compose)
    implementation(libs.lifecycle.compose); implementation(libs.lifecycle.viewmodel)
    implementation(libs.hilt); implementation(libs.hilt.navigation); kapt(libs.hilt.compiler)
    implementation(libs.room); implementation(libs.room.ktx); kapt(libs.room.compiler)
    implementation(libs.work); implementation(libs.datastore); implementation(libs.coroutines.android)
    implementation(libs.code.scanner)

    implementation(project(":domain"))

    debugImplementation(libs.compose.tooling)
    testImplementation(libs.junit); testImplementation(libs.coroutines.test)
    androidTestImplementation(libs.compose.test)

}
