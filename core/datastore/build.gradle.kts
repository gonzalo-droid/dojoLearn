plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.hilt)
}

android {
    namespace = "com.gondroid.dojolearn.core.datastore"
}

dependencies {
    implementation(libs.datastore.preferences)
    implementation(libs.security.crypto)
}
