plugins {
    id("com.android.application") version "9.4.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21"
}

android {
    namespace = "com.fuad00.atlas"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.fuad00.atlas"
        minSdk = 28
        targetSdk = 37
        versionCode = 4
        versionName = "1.2.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Make the release independent of whether the source came from Git or a ZIP.
    buildTypes.getByName("release").vcsInfo.include = false
    // Omit encrypted dependency metadata so third parties can compare rebuilt APKs.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
    // Keep every language available offline after an app bundle install.
    bundle { language { enableSplit = false } }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    testImplementation("junit:junit:4.13.2")
}
