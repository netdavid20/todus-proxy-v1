plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.todus.proxy"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.todus.proxy"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        ndk { abiFilters += listOf("armeabi-v7a","arm64-v8a","x86","x86_64") }
    }
    buildTypes { debug { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources { excludes += listOf("META-INF/*.kotlin_module", "META-INF/DEPENDENCIES") } }
}
configurations.all {
    exclude(group = "xpp3", module = "xpp3")
}
dependencies {
    implementation("org.igniterealtime.smack:smack-tcp:4.4.6") { exclude(group = "xpp3", module = "xpp3") }
    implementation("org.igniterealtime.smack:smack-android:4.4.6") { exclude(group = "xpp3", module = "xpp3") }
    implementation("org.igniterealtime.smack:smack-im:4.4.6") { exclude(group = "xpp3", module = "xpp3") }
    implementation("org.igniterealtime.smack:smack-extensions:4.4.6") { exclude(group = "xpp3", module = "xpp3") }
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
}
