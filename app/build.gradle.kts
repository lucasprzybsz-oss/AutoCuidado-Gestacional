plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.autocuidado"
    compileSdk {
        version = release(37)
    }

    sourceSets.named("main") {
        res.directories.addAll(
            listOf(
                "src/main/layouts/fragments",
                "src/main/layouts/activity",
                "src/main/layouts/component",
                "src/main/imagens",
            )
        )
    }

    defaultConfig {
        applicationId = "com.example.autocuidado"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Import the Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    // Firebase Authentication - Login e cadastro
    implementation("com.google.firebase:firebase-auth")
    // Cloud Firestore - Banco de dados
    implementation("com.google.firebase:firebase-firestore")

    implementation("com.google.firebase:firebase-analytics")


    implementation("androidx.navigation:navigation-fragment:2.9.0")
    implementation("androidx.navigation:navigation-ui:2.9.0")




    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")





    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
