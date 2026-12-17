// Kotlin and Compose Multiplatform for a module (#767). It does not apply the Java conventions:
// they
// apply the java plugin, which Kotlin Multiplatform rejects. Tests, coverage and formatting follow
// in later issues.
import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  kotlin("multiplatform")
  id("org.jetbrains.kotlin.plugin.compose")
  id("org.jetbrains.compose")
}

kotlin {
  jvm()
  // maintainer decision: explicit visibility and types on public declarations
  explicitApi = ExplicitApiMode.Strict
  compilerOptions {
    allWarningsAsErrors = true
    // reads the @NullMarked Java API as non-null
    freeCompilerArgs.add("-Xjspecify-annotations=strict")
  }
  jvm {
    compilerOptions {
      // the Java modules compile for release 21; Gradle downloads no JDK, so no jvmToolchain
      jvmTarget = JvmTarget.JVM_21
      freeCompilerArgs.add("-Xjdk-release=21")
    }
  }
}

// gradle.lockfile, which the OSV-Scanner reads (docs/BUILD.md). No failOnVersionConflict: the
// Compose
// libraries bring many AndroidX versions
dependencyLocking { lockAllConfigurations() }

// "allDependencies --write-locks" rewrites every gradle.lockfile
tasks.register<DependencyReportTask>("allDependencies")
