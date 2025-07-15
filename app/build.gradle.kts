import java.util.Properties

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")

if (localPropertiesFile.exists() && localPropertiesFile.isFile) {
    try {
        localPropertiesFile.inputStream().use { input ->
            localProperties.load(input)
        }
        println("Successfully loaded local.properties.")
    } catch (e: Exception) {
        println("Warning: Could not load local.properties: ${e.message}")
    }
} else {
    println("Warning: local.properties file not found at ${localPropertiesFile.absolutePath}. API key (GEMINI_API_KEY) will be missing or empty.")
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.happyhabits"
    compileSdk = 35

    // --- ENABLE buildConfig HERE ---
    buildFeatures {
        buildConfig = true
    }
    // --- END ---

    defaultConfig {
        applicationId = "com.example.happyhabits"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val geminiApiKey = localProperties.getProperty("GEMINI_API_KEY", "")

        if (geminiApiKey.isNullOrEmpty()) {
            println("Warning from build.gradle: GEMINI_API_KEY is not set in local.properties or is empty.")
        } else {
            println("Info from build.gradle: GEMINI_API_KEY was found in local.properties.")
        }

        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // AndroidX dependencies - IMPLEMENTATION
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Test dependencies - DIRECT DECLARATION
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")

    // Google Generative AI for Android (for Gemini)
    implementation("com.google.ai.client.generativeai:generativeai:0.7.0")

    // Coroutines for asynchronous operations (Gemini SDK uses them)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Lifecycle KTX for lifecycleScope (recommended for coroutines in Activities/Fragments)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")

    // Data Visualization dependency
    implementation(libs.mpandroidchart)
    //RecyclerView dependency
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Typewriter effect dependency
    implementation("com.github.NitishGadangi:TypeWriter-TextView:v1.3")
}
