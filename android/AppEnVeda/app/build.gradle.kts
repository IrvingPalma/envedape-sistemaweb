plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
}

android {
    namespace = "com.example.appenveda"
    compileSdk = 34
    buildFeatures {
        viewBinding =true
        compose =true
    }
    defaultConfig {
        applicationId = "com.example.appenveda"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation ("androidx.camera:camera-core:1.0.1")
    implementation ("androidx.camera:camera-camera2:1.0.1")
    implementation ("androidx.camera:camera-lifecycle:1.0.1")
    implementation ("androidx.camera:camera-view:1.0.0-alpha27")
    implementation ("androidx.camera:camera-extensions:1.0.0-alpha27")
    implementation(libs.androidx.core.ktx) {
        exclude(group = "com.android.support")
    }
    implementation(libs.androidx.lifecycle.runtime.ktx) {
        exclude(group = "com.android.support")
    }
    implementation(libs.androidx.activity.compose){
        exclude(group = "com.android.support")
    }
    implementation(platform(libs.androidx.compose.bom)){
        exclude(group = "com.android.support")
    }
    implementation("com.squareup.okhttp3:okhttp:4.9.2")
    implementation(libs.androidx.ui){
        exclude(group = "com.android.support")
    }
    implementation(libs.androidx.ui.graphics){
        exclude(group = "com.android.support")
    }
    implementation(libs.androidx.ui.tooling.preview){
        exclude(group = "com.android.support")
    }
    implementation("com.github.prolificinteractive:material-calendarview:2.0.1"){
        exclude(group = "com.android.support")
    }
    implementation(libs.androidx.material3){
        exclude(group = "com.android.support")
    }
    implementation("androidx.appcompat:appcompat:1.6.0"){
        exclude(group = "com.android.support")
    }
    implementation("com.google.android.material:material:1.6.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.google.code.gson:gson:2.8.8")
    implementation(libs.androidx.activity){
        exclude(group = "com.android.support")
    }
    implementation(libs.androidx.constraintlayout){
        exclude(group = "com.android.support")
    }
    implementation("com.github.bumptech.glide:glide:4.12.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.12.0")
    testImplementation(libs.junit)
    implementation("androidx.recyclerview:recyclerview:1.2.1"){
        exclude(group = "com.android.support")
    }
    implementation("androidx.viewpager2:viewpager2:1.0.0"){
        exclude(group = "com.android.support")
    }
    implementation("androidx.cardview:cardview:1.0.0"){
        exclude(group = "com.android.support")
    }
    androidTestImplementation(libs.androidx.junit){
        exclude(group = "com.android.support")
    }
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.5.1")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
    androidTestImplementation("com.squareup.okhttp3:mockwebserver:4.9.1")
    androidTestImplementation(libs.androidx.espresso.core){
        exclude(group = "com.android.support")
    }
    androidTestImplementation(platform(libs.androidx.compose.bom)){
        exclude(group = "com.android.support")
    }
    androidTestImplementation(libs.androidx.ui.test.junit4){
        exclude(group = "com.android.support")
    }
    debugImplementation(libs.androidx.ui.tooling){
        exclude(group = "com.android.support")
    }
    debugImplementation(libs.androidx.ui.test.manifest){
        exclude(group = "com.android.support")
    }
}
