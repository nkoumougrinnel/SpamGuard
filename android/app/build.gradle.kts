plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.supptic.spamguard"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.supptic.spamguard"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
        implementation (libs.appcompat )
        implementation (libs.material )
        implementation (libs.activity.ktx)
        implementation (libs.constraintlayout )
        testImplementation (libs.junit)
        androidTestImplementation (libs.ext.junit)
        androidTestImplementation (libs.espresso.core)
        implementation ("androidx.recyclerview:recyclerview:1.4.0")
        implementation ("androidx.lifecycle:lifecycle-viewmodel:2.11.0")
        implementation ("androidx.lifecycle:lifecycle-livedata:2.11.0")
        implementation (libs.ext.junit)
    implementation ("com.squareup.retrofit2:retrofit:2.11.0")
    implementation ("com.google.code.gson:gson:2.10.1")
    implementation ("com.squareup.retrofit2:converter-gson:2.11.0")
    }
