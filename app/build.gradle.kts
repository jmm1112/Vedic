plugins {
    id("vedic.android.application")
    id("vedic.android.compose")
    id("vedic.android.hilt")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.aboutlibraries.android)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.vedic.app"

    defaultConfig {
        applicationId = "com.vedic.app"
        versionCode = 2
        versionName = "0.2.0-alpha"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    buildFeatures {
        buildConfig = true
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/*.version",
                "META-INF/proguard/*",
                "META-INF/**/LICENSE.txt",
            )
        }
    }
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.security)
    implementation(projects.core.datastore)
    implementation(projects.core.database)
    implementation(projects.core.navigation)
    implementation(projects.core.designsystem)
    implementation(projects.core.ui)
    implementation(projects.core.localisation)
    implementation(projects.core.network)
    implementation(projects.core.rag)
    implementation(projects.core.ai)
    implementation(projects.core.artwork)
    implementation(projects.core.audio)
    implementation(projects.data.scripture)
    implementation(projects.data.notes)
    implementation(projects.data.learning)
    implementation(projects.feature.home)
    implementation(projects.feature.library)
    implementation(projects.feature.reader)
    implementation(projects.feature.search)
    implementation(projects.feature.notes)
    implementation(projects.feature.settings)
    implementation(projects.feature.ai)
    implementation(projects.feature.learning)
    implementation(projects.feature.widgets)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.compose.material3.adaptive.nav.suite)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.aboutlibraries.compose.m3)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.ai)
    implementation(libs.firebase.appcheck.recaptcha)
    implementation(libs.firebase.appcheck.debug)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.room.runtime)
    testImplementation(libs.room.ktx)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
    debugImplementation(libs.leakcanary.android)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.compose.ui.test.junit4)
}

tasks.matching { it.name.startsWith("prepareLibraryDefinitions") }.configureEach {
    val rawDirs = listOf(
        layout.buildDirectory.dir("generated/aboutLibraries/debug/res/raw"),
        layout.buildDirectory.dir("generated/aboutLibraries/release/res/raw"),
    )
    doFirst {
        rawDirs.forEach { it.get().asFile.mkdirs() }
    }
}
