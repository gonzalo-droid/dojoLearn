plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.gondroid.dojolearn.core.datastore"
}

dependencies {
    implementation(libs.datastore.preferences)
}
