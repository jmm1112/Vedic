plugins {
    id("vedic.android.library")
    id("vedic.android.hilt")
}

android {
    namespace = "com.vedic.app.core.common"
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
