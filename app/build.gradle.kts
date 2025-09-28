plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.codehunter.bluecarbon"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.codehunter.bluecarbon"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.auth)
    implementation(libs.google.firebase.firestore)
    implementation(libs.google.firebase.storage)
    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.firebase.database)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation (libs.constraintlayout.v214)
    implementation (libs.lottie)
    implementation (libs.recyclerview)
    implementation (libs.glide)
    annotationProcessor (libs.compiler)

    implementation (libs.circleimageview)

    implementation (libs.navigation.fragment)
    implementation (libs.navigation.ui)

    implementation (libs.play.services.auth)

    implementation (libs.cloudinary.android)

    implementation ("com.tbuonomo:dotsindicator:4.3")

    // Location
    implementation (libs.play.services.location)

}