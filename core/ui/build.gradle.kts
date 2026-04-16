plugins {
    alias(libs.plugins.convention.android.library.compose)
}

android {
    namespace = "com.gondroid.dojolearn.core.ui"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.compose.ui.text.google.fonts)
    implementation(libs.compose.material.icons.extended)
}
