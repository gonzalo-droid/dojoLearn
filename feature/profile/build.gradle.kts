plugins {
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.gondroid.dojolearn.feature.profile"
}

dependencies {
    implementation(project(":core:network"))
    implementation(libs.compose.material.icons.extended)
    implementation(project(":core:ui"))
    implementation(project(":core:datastore"))
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.coil.compose)
}
