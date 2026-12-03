plugins {
    `kotlin-dsl`
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.hilt.gradlePlugin)
    compileOnly(libs.room.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("vedicAndroidApplication") {
            id = "vedic.android.application"
            implementationClass = "com.vedic.app.buildlogic.VedicAndroidApplicationPlugin"
        }
        register("vedicAndroidLibrary") {
            id = "vedic.android.library"
            implementationClass = "com.vedic.app.buildlogic.VedicAndroidLibraryPlugin"
        }
        register("vedicCompose") {
            id = "vedic.android.compose"
            implementationClass = "com.vedic.app.buildlogic.VedicComposePlugin"
        }
        register("vedicHilt") {
            id = "vedic.android.hilt"
            implementationClass = "com.vedic.app.buildlogic.VedicHiltPlugin"
        }
        register("vedicRoom") {
            id = "vedic.android.room"
            implementationClass = "com.vedic.app.buildlogic.VedicRoomPlugin"
        }
    }
}
