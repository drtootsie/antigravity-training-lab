import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

val localProperties = Properties().apply {
  val file = rootProject.file("local.properties")
  if (file.exists()) {
    file.inputStream().use(::load)
  }
}

fun secretField(propKey: String, envKey: String): String {
  val value = localProperties.getProperty(propKey) ?: System.getenv(envKey) ?: ""
  val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
  return "\"$escaped\""
}

android {
  namespace = "com.example.traininglab"
  compileSdk {
    version = release(37) {
      minorApiLevel = 2
    }
  }
  defaultConfig {
    applicationId = "com.example.traininglab"
    minSdk = 26
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"
    buildConfigField("String", "GOOGLE_TASKS_CLIENT_ID", secretField("google.tasks.clientId", "GOOGLE_TASKS_CLIENT_ID"))
    buildConfigField("String", "GOOGLE_TASKS_CLIENT_SECRET", secretField("google.tasks.clientSecret", "GOOGLE_TASKS_CLIENT_SECRET"))
    buildConfigField("String", "GOOGLE_TASKS_REFRESH_TOKEN", secretField("google.tasks.refreshToken", "GOOGLE_TASKS_REFRESH_TOKEN"))
    buildConfigField("String", "GOOGLE_TASKS_QUEUE_LIST_ID", secretField("google.tasks.queueListId", "GOOGLE_TASKS_QUEUE_LIST_ID"))
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = true
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)

  testImplementation(libs.junit)
}
