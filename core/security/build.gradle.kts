plugins {
    id("vedic.android.library")
    id("vedic.android.hilt")
}

android {
    namespace = "com.vedic.app.core.security"
}

dependencies {
    implementation(projects.core.common)
    implementation(libs.tink.android)
    implementation(libs.androidx.biometric)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
}
