plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.halohendiana.titipbeliin"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.halohendiana.titipbeliin"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Kunci tetap datang dari GitHub Secrets (lihat buat-kunci.sh). Tanpa itu dipakai kunci debug.
    val berkasKunci = System.getenv("KUNCI_BERKAS")?.takeIf { it.isNotEmpty() }
    signingConfigs {
        if (berkasKunci != null) create("tetap") {
            storeFile = file(berkasKunci)
            storeType = "PKCS12"
            storePassword = System.getenv("KUNCI_SANDI")
            keyAlias = "titipbeliin"
            keyPassword = System.getenv("KUNCI_SANDI")
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName(if (berkasKunci != null) "tetap" else "debug")
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.09.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.3")
    implementation("androidx.core:core-ktx:1.17.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
}
