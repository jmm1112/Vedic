plugins {
    id("vedic.android.library")
    id("vedic.android.compose")
    id("vedic.android.hilt")
}

android {
    namespace = "com.vedic.app.feature.settings"
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.navigation)
    implementation(projects.core.designsystem)
    implementation(projects.core.ui)
    implementation(projects.core.datastore)
    implementation(projects.core.network)
    implementation(projects.core.ai)
    implementation(projects.core.localisation)
    implementation(projects.data.scripture)
    implementation(projects.data.notes)
    implementation(projects.data.learning)
    implementation(projects.feature.widgets)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.coil.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.work.runtime.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.work.testing)
}
