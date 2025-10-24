// settings.gradle.kts (Arquivo de Nível de Projeto/Raiz)

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// O BLOCO PLUGINS ESTÁ VAZIO AQUI!
plugins {
    // SEM PLUGINS AQUI. ELES SERÃO DEFINIDOS NO BUILD.GRADLE.KTS DO MÓDULO.
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "leafyAndroid"
include(":app")