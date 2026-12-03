plugins {
    id("vedic.android.library")
    id("vedic.android.hilt")
    id("vedic.android.room")
}

android {
    namespace = "com.vedic.app.core.database"
    sourceSets["test"].assets.srcDir("$projectDir/schemas")
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)

    implementation(libs.room.paging)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.room.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
