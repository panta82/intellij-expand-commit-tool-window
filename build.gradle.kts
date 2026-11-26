plugins {
  id("java")
  id("org.jetbrains.kotlin.jvm") version "2.1.21"
  id("org.jetbrains.intellij.platform") version "2.6.0"
}

group = "com.github.ivw"
version = "1.1"

kotlin {
  jvmToolchain(21)
}

repositories {
  mavenCentral()
  intellijPlatform {
    defaultRepositories()
  }
}

// Configure Gradle IntelliJ Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
  intellijPlatform {
    create("IC", "2024.2.5")
    bundledModule("intellij.platform.vcs.impl")
    testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)

  }
}

intellijPlatform {
  pluginConfiguration {
    ideaVersion {
      sinceBuild = "242"
    }

    changeNotes = """
      Expand refreshed commit trees and add an IDE-wide directory grouping preference.
    """.trimIndent()
  }

  pluginVerification {
    ides {
      recommended()
    }
  }
}
