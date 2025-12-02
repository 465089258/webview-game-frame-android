import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Properties

fun getVersionName(): String {
    val now = LocalDate.now()
    val mainVersion = now.year - 2025 + 1
    val suffix = now.format(DateTimeFormatter.ofPattern("MM.dd"))
    return "$mainVersion.$suffix"
}

fun getVersionCode(): Int {
    val versionFile = file("version.properties")
    versionFile.parentFile.mkdirs()
    val versionProps = Properties()
    var versionCode = 0
    if (versionFile.exists()) {
        versionFile.inputStream().use { fis ->
            versionProps.load(fis)
            versionCode = versionProps.getProperty("VERSION_CODE").toIntOrNull() ?: 0
        }
    }
    versionCode += 1
    versionFile.outputStream().use { fos ->
        versionProps.setProperty("VERSION_CODE", versionCode.toString())
        versionProps.store(fos, "Auto-incremented by build script")
    }
    return versionCode
}
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}
googleServices {
    disableVersionCheck = true
}
android {
    namespace = "com.ggbo.fh9w.csan"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ggbo.fh9w.csan"
        minSdk = 26
        targetSdk = 35
        versionCode = getVersionCode()
        versionName = getVersionName()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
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
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(kotlin("reflect"))
    implementation(files("libs/webviewkit-1.0.1122.27-release.aar"))
    implementation(files("libs/lunlibrary-TFSGB1-release.aar"))
    implementation(files("libs/sdk-release.aar"))
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.8.20")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.browser:browser:1.5.0")
    implementation(platform("com.squareup.okhttp3:okhttp-bom:4.11.0"))
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.adjust.sdk:adjust-android:5.0.0")
    implementation("com.android.installreferrer:installreferrer:2.2")
    implementation("com.adjust.sdk:adjust-android-webbridge:5.0.0")
    implementation("com.google.android.gms:play-services-ads-identifier:18.0.1")
    implementation("com.google.android.gms:play-services-analytics:17.0.0")
    implementation("com.google.android.gms:play-services-auth:19.0.0")
    implementation("com.facebook.android:facebook-login:latest.release")
    implementation(platform("com.google.firebase:firebase-bom:28.3.1"))
    implementation("com.google.firebase:firebase-core")
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("com.google.firebase:firebase-analytics")
    implementation(libs.gson)
    implementation(libs.com.android.billingclient.billing2)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}