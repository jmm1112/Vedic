plugins {
    id("vedic.android.library")
    id("vedic.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vedic.app.data.notes"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.security)
    implementation(projects.core.database)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.room.testing)
}
