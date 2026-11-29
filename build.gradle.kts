plugins {
  id("java")
  id("org.jetbrains.kotlin.jvm") version "2.1.21"
  id("org.jetbrains.intellij.platform") version "2.6.0"
}

group = "com.github.panta82"
version = "1.2"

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
      The fork now has its own plugin ID and receives updates from its GitHub releases.
    """.trimIndent()
  }

  pluginVerification {
    ides {
      recommended()
    }
  }
}
