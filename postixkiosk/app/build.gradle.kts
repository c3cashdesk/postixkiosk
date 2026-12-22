import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "de.ccc.events.postixkiosk"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "de.ccc.events.postixkiosk"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "40.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        var postix_url = "http://172.23.23.1/"
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
                buildConfigField("String", "POSTIX_URL", "\"" + postix_url + "\"")
            }
        }
        debug {
            isDebuggable = true
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            try {
                var properties = Properties()
                properties.load(project.rootProject.file("local.properties").inputStream())
                postix_url = if (properties.getProperty("postix.url") == null) {
                    "\"" + postix_url + "\""
                } else {
                    "\"" + properties.getProperty("postix.url") + "\""
                }
            } catch (e: Exception) {
            }
            buildConfigField("String", "POSTIX_URL", postix_url)
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}