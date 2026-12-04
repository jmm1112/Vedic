plugins {
    id("vedic.android.library")
    id("vedic.android.hilt")
}

android {
    namespace = "com.vedic.app.core.audio"
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)

    api(libs.media3.exoplayer)
    api(libs.media3.session)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
}
