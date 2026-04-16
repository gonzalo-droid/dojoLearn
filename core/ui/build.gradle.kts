plugins {
    alias(libs.plugins.convention.android.library.compose)
}

android {
    namespace = "com.gondroid.dojolearn.core.ui"
}

dependencies {
    implementation(libs.coil.compose)
}
