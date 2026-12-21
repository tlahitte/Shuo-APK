plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.shuo.travel"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.shuo.travel"
        minSdk = 26
        targetSdk = 36
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        create("release") {
            val path = providers.environmentVariable("SHUO_KEYSTORE").orNull
            if (path != null) {
                storeFile = file(path)
                storePassword = providers.environmentVariable("SHUO_STORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("SHUO_KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("SHUO_KEY_PASSWORD").orNull
            }
        }
        create("upload") {
            providers.environmentVariable("SHUO_UPLOAD_KEYSTORE").orNull?.let { path ->
                storeFile = file(path)
                storePassword = providers.environmentVariable("SHUO_UPLOAD_PASSWORD").orNull
                keyAlias = "shuo-upload"
                keyPassword = storePassword
            }
        }
    }
    // Distribute font and icon license notices with each copy of the app.
    sourceSets.getByName("main").assets.srcDir(rootProject.file("docs/licenses"))
    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            versionCode = 4
            signingConfig = signingConfigs.getByName("release")
            val repo = providers.gradleProperty("shuoUpdateRepository").orElse("tlahitte/Shuo-APK").get()
            require(repo.isEmpty() || repo.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+")))
            buildConfigField("String", "UPDATE_REPOSITORY", "\"$repo\"")
        }
        create("play") {
            dimension = "distribution"
            // Keep the Play build installable over the same version from GitHub.
            versionCode = 5
            signingConfig = signingConfigs.getByName("upload")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("preview") {
            initWith(getByName("release"))
            applicationIdSuffix = ".preview"
            versionNameSuffix = "-preview"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    // Every supported language must remain available when the device is offline.
    bundle { language { enableSplit = false } }
    testOptions { unitTests.isIncludeAndroidResources = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}
androidComponents {
    beforeVariants(selector().withBuildType("preview")) {
        if (it.productFlavors.any { flavor -> flavor.second == "play" }) it.enable = false
    }
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.04.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.9")
    implementation("androidx.room:room-runtime:2.7.1")
    implementation("androidx.room:room-ktx:2.7.1")
    ksp("androidx.room:room-compiler:2.7.1")
    implementation("androidx.datastore:datastore-preferences:1.1.4")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core-ktx:1.6.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.04.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
