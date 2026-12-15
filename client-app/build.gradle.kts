plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.services)
  alias(libs.plugins.google.devtools.ksp)
}

import java.util.Properties

// API base URL (override per dev machine in local.properties: apiUrl=http://192.168.1.7:8080/api/)
val localProps = Properties().apply {
  val f = rootProject.file("local.properties")
  if (f.exists()) load(f.inputStream())
}
val apiUrl: String = localProps.getProperty("apiUrl", "http://129.38.111.104:8080/api/")

// Versión real de la compilación: <base>.<nº de commits del repo>.
// Ej.: galibuVersion=1.0 y 153 commits -> "1.0.153".
val buildNumber = providers.exec {
  commandLine("git", "rev-list", "--count", "HEAD")
  workingDir = rootDir
}.standardOutput.asText.map { it.trim().toIntOrNull() ?: 1 }
val appVersion: String =
  "${providers.gradleProperty("galibuVersion").get()}.${buildNumber.get()}"

android {
  namespace = "com.galibu.client"
  compileSdk = 37

  defaultConfig {
    applicationId = "com.galibu.client"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = appVersion
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    buildConfigField("String", "API_URL", "\"$apiUrl\"")
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      val ksFile = file(keystorePath)
      if (ksFile.exists()) {
        storeFile = ksFile
        storePassword = System.getenv("STORE_PASSWORD")
        keyAlias = "upload"
        keyPassword = System.getenv("KEY_PASSWORD")
      }
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      val releaseSigning = signingConfigs.getByName("release")
      if (releaseSigning.storeFile != null && releaseSigning.storeFile!!.exists()) {
        signingConfig = releaseSigning
      }
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
}

dependencies {
  implementation(project(":core"))
  implementation(project(":professional-app"))
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.firebase.auth)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.storage)
  implementation(libs.play.services.auth)
  implementation(libs.play.services.base)
  implementation(libs.retrofit)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  debugImplementation(libs.androidx.compose.ui.tooling)
}
