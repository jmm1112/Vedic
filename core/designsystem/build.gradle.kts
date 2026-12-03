plugins {
    id("vedic.android.library")
    id("vedic.android.compose")
}

android {
    namespace = "com.vedic.app.core.designsystem"
}

dependencies {
    api(projects.core.model)
    api(libs.compose.ui)
    api(libs.compose.foundation)
    api(libs.compose.animation)
    api(libs.compose.material3)
    api(libs.compose.material3.window.size)
    api(libs.compose.material.icons.core)
    api(libs.compose.material.icons.extended)
    api(libs.kyant.backdrop)
    api(libs.kyant.shapes)
    api(libs.haze)
    api(libs.haze.blur)
    api(libs.haze.blur.materials)
    api(libs.haze.blur.material3)

    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
}
