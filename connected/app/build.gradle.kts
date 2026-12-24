plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.aziz.ai"
    compileSdk = 37
    bundle.language.enableSplit = false
    defaultConfig {
        applicationId = "com.aziz.ai.groq"
        minSdk = 29
        targetSdk = 37
        versionCode = 4
        testInstrumentationRunner = "com.aziz.ai.FoundationChecks"
        versionName = "0.1.2-groq"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    testImplementation("junit:junit:4.13.2")
}
