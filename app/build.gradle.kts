plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.zoomfocus.cam"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.zoomfocus.cam"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
    buildFeatures { viewBinding = false }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.camera:camera-core:1.4.2")
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    implementation("androidx.camera:camera-video:1.4.2")
    implementation("com.google.mediapipe:tasks-vision:0.10.21")
}

val modelFile = layout.projectDirectory.file("src/main/assets/hand_landmarker.task")
tasks.register("downloadHandModel") {
    outputs.file(modelFile)
    doLast {
        val target = modelFile.asFile
        if (!target.exists() || target.length() < 1_000_000L) {
            target.parentFile.mkdirs()
            val url = java.net.URL("https://storage.googleapis.com/mediapipe-models/hand_landmarker/hand_landmarker/float16/latest/hand_landmarker.task")
            url.openStream().use { input -> target.outputStream().use { output -> input.copyTo(output) } }
        }
        check(target.exists() && target.length() > 1_000_000L) { "Téléchargement du modèle MediaPipe incomplet" }
    }
}
tasks.named("preBuild").configure { dependsOn("downloadHandModel") }
