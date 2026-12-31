plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.colossalgrupo.studioflow"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.colossalgrupo.studioflow"
        minSdk = 26
        targetSdk = 36
        // A pipeline de publicação passa -PversionCode (o Play exige um número novo a cada envio).
        val buildNumber = providers.gradleProperty("versionCode").orNull?.toInt()
        versionCode = buildNumber ?: 1
        versionName = "0.1.${buildNumber ?: 0}"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // ID público do login com Google, lido de gradle.properties (vazio = indisponível).
        val googleClientId = providers.gradleProperty("googleClientId").getOrElse("")
        buildConfigField("String", "GOOGLE_CLIENT_ID", "\"$googleClientId\"")
    }

    // Um app por ambiente: hml (testes) e prod (clientes). O applicationId diferente deixa os
    // dois instalados no mesmo aparelho. A URL de cada um fica em gradle.properties.
    flavorDimensions += "ambiente"
    productFlavors {
        create("hml") {
            dimension = "ambiente"
            applicationIdSuffix = ".hml"
            versionNameSuffix = "-hml"
            val apiUrl = providers.gradleProperty("apiBaseUrlHml").get()
            buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
            val cardKey = providers.gradleProperty("cardPublicKeyHml").getOrElse("")
            buildConfigField("String", "CARD_PUBLIC_KEY", "\"$cardKey\"")
        }
        create("prod") {
            dimension = "ambiente"
            val apiUrl = providers.gradleProperty("apiBaseUrlProd").get()
            buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
            val cardKey = providers.gradleProperty("cardPublicKeyProd").getOrElse("")
            buildConfigField("String", "CARD_PUBLIC_KEY", "\"$cardKey\"")
        }
    }

    // Chave de upload do Play: só existe na pipeline (segredos do ambiente play-internal).
    // Sem ela, o release sai sem assinatura.
    val uploadKeystore = System.getenv("UPLOAD_KEYSTORE_FILE")
    signingConfigs {
        if (uploadKeystore != null) {
            create("upload") {
                storeFile = file(uploadKeystore)
                storePassword = System.getenv("UPLOAD_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("UPLOAD_KEY_ALIAS")
                keyPassword = System.getenv("UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // Pacote próprio, para o app do Android Studio conviver com o instalado pelo Play.
            applicationIdSuffix = ".dev"

            // Para um backend local, passe -PapiBaseUrl (no emulador: http://10.0.2.2:8080/).
            // Só vale no debug, e substitui a URL do ambiente.
            providers.gradleProperty("apiBaseUrl").orNull?.let {
                buildConfigField("String", "API_BASE_URL", "\"$it\"")
            }
        }
        release {
            signingConfig = signingConfigs.findByName("upload")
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

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization.converter)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    testImplementation(libs.junit)
    testImplementation(platform(libs.koin.bom))
    testImplementation(libs.koin.test.junit4)
    testImplementation(libs.okhttp.mockwebserver)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
