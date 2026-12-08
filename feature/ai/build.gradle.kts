plugins {
    id("vedic.android.library")
    id("vedic.android.compose")
    id("vedic.android.hilt")
}

android {
    namespace = "com.vedic.app.feature.ai"
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.navigation)
    implementation(projects.core.designsystem)
    implementation(projects.core.ui)
    implementation(projects.core.datastore)
    implementation(projects.core.security)
    implementation(projects.core.network)
    implementation(projects.core.rag)
    implementation(projects.core.ai)
    implementation(projects.data.notes)
    implementation(projects.data.learning)

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.coil.compose)
    implementation(libs.navigation3.runtime)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
}
