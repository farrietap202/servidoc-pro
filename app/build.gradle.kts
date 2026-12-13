plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.francisco.servidocpro"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.francisco.servidocpro"
        minSdk = 30 // Android 11+
        targetSdk = 35
        versionCode = 10
        versionName = "1.0.8"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Dos canales instalables por separado:
    //  - stable: com.francisco.servidocpro, firmado con keystore/servidocpro-release.jks
    //  - beta:   com.francisco.servidocpro.beta, firmado con keystore/servidocpro-beta.jks
    flavorDimensions += "channel"
    productFlavors {
        create("stable") {
            dimension = "channel"
            resValue("string", "app_name", "ServiDoc Pro")
            buildConfigField("String", "UPDATE_CHANNEL", "\"stable\"")
        }
        create("beta") {
            dimension = "channel"
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta.2"
            resValue("string", "app_name", "ServiDoc Pro Beta")
            buildConfigField("String", "UPDATE_CHANNEL", "\"beta\"")
        }
    }

    signingConfigs {
        create("release") {
            val keystoreFile = file("../keystore/servidocpro-release.jks")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = System.getenv("KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() } ?: "ServiDocPro2026!"
                keyAlias = System.getenv("KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "servidocpro"
                keyPassword = System.getenv("KEY_PASSWORD")?.takeIf { it.isNotBlank() } ?: "ServiDocPro2026!"
            }
        }
        create("beta") {
            val keystoreFile = file("../keystore/servidocpro-beta.jks")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = System.getenv("BETA_KEYSTORE_PASSWORD") ?: ""
                keyAlias = System.getenv("BETA_KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "servidocpro-beta"
                keyPassword = System.getenv("BETA_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
                    ?: System.getenv("BETA_KEYSTORE_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    // Cada canal usa su propia llave (si el archivo existe); si no, el APK sale sin firmar.
    productFlavors.forEach { flavor ->
        val cfg = signingConfigs.findByName(if (flavor.name == "beta") "beta" else "release")
        if (cfg?.storeFile?.exists() == true) {
            flavor.signingConfig = cfg
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { test ->
                // Capturas de pantalla (Robolectric + Roborazzi) solo con -Pscreenshots
                if (project.hasProperty("screenshots")) {
                    test.systemProperty("roborazzi.test.record", "true")
                    test.filter.includeTestsMatching("*.screenshots.*")
                } else {
                    test.exclude("**/screenshots/**")
                }
            }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.36.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.36.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test:core:1.6.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
