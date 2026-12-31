buildscript {
    dependencies {
        // O AGP 9 já traz suporte a Kotlin embutido; esta linha fixa a versão do compilador
        // para que coincida com a do plugin do Compose.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
