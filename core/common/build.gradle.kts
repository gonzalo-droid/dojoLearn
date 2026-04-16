plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.gondroid.dojolearn.core.common"
}

dependencies {
    implementation(libs.coroutines.android)
}
