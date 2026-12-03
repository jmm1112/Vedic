plugins {
    id("vedic.android.library")
    id("vedic.android.compose")
    id("vedic.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vedic.app.core.navigation"
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
}
