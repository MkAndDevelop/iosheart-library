import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.serialization)
    id("maven-publish")
}

version = "1.0.0"

kotlin {
    androidTarget {
        publishLibraryVariants("release")
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    val xcf = XCFramework()

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "library"
            isStatic = true
            xcf.add(this)

            freeCompilerArgs += listOf("-opt-in=kotlin.RequiresOptIn")
            linkerOpts.addAll(
                listOf(
                    "-Xlinker", "-S",
                    "-Xlinker", "-x",
                    "-Xlinker", "--strip-debug",
                    "-Xlinker", "--strip-unneeded",
                    "-Xlinker", "--strip-all"
                )
            )

        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.commonMain)
        }
        iosMain.dependencies {
            implementation(libs.bundles.iosMain)
        }
    }
}

android {
    namespace = "com.forkmpteam.iosheart.library"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

publishing {
    publications {
        register<MavenPublication>("release") {
            afterEvaluate {
                from(components["release"])
                groupId = "com.github.MkAndDevelop"
                artifactId = "iosheart-library"
                version = "1.0.1"
            }
        }
    }
}
