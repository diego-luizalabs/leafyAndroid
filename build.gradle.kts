// build.gradle.kts (Module: app)

// APLICAÇÃO DOS PLUGINS COM VERSÃO EXPLÍCITA AQUI:
plugins {
    id("com.android.application") version "8.13.0" // CHAVE: VERSÃO CORRETA APLICADA DIRETAMENTE
    id("org.jetbrains.kotlin.android") version "1.9.23"
    id("com.google.gms.google-services") version "4.4.1"
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.23"
}

android {
    namespace = "com.example.leafyandroid.ui"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.leafyandroid"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Componentes Compose e Core
    implementation(platform("androidx.compose:compose-bom:2023.03.00"))
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.1")

    // ViewModel e Navegação
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
    implementation("androidx.navigation:navigation-compose:2.7.5")

    // ===== DEPENDÊNCIAS DO FIREBASE E KOTLIN =====
    implementation(platform("com.google.firebase:firebase-bom:32.7.1"))

    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")

    // Coil (Carregamento de Imagens)
    implementation("io.coil-kt:coil-compose:2.4.0")

    // Compose UI
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
}