import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.2.21"
    id("org.jetbrains.intellij.platform")
}

group = "com.riderbrackets"
version = "0.1.0"

kotlin.compilerOptions {
    jvmTarget.set(JvmTarget.JVM_21)
}

dependencies {
    intellijPlatform {
        rider("2026.1.2") {
            useInstaller = false
        }
        pluginVerifier()
        zipSigner()
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Rider Brackets"
        version = project.version.toString()

        ideaVersion {
            sinceBuild = "261"
        }

        vendor {
            name = "Rider Brackets"
        }
    }

    pluginVerification {
        ides {
            recommended()
        }
    }
}
