plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "br.komeco.ir"
    compileSdk = 34
    defaultConfig {
        applicationId = "br.komeco.ir"
        minSdk = 21
        targetSdk = 34
        versionCode = 3
        versionName = "1.2"
    }
    // release assinado com a chave debug: instala direto no celular
    buildTypes { release { signingConfig = signingConfigs.getByName("debug") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
