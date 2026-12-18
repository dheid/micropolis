// Kotlin and Compose Multiplatform for a module (#767). It does not apply the Java conventions:
// they apply the java plugin, which Kotlin Multiplatform rejects. Tests, coverage and formatting
// come from micropolis.test-tasks, micropolis.kotlin-coverage and micropolis.formatting.
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import com.android.build.api.dsl.Lint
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

// The Android target needs an Android SDK and the Android Gradle Plugin, whose deprecation
// warnings --warning-mode=fail rejects, so a build without SDK does not apply it.
// settings.gradle.kts detects the SDK (docs/BUILD.md).
if (gradle.extra["androidSdkPresent"] == true) {
  apply(plugin = "com.android.kotlin.multiplatform.library")
  // the KMP library plugin has no lint of its own; the standalone plugin lints the Kotlin
  // Multiplatform module, the Compose checks of the AndroidX libraries included
  apply(plugin = "com.android.lint")
  // lint's own tool class path brings vulnerable libraries, which dependency review rejects (the
  // same as for the plugin class path of build-logic/build.gradle.kts)
  val catalog = the<VersionCatalogsExtension>().named("libs")
  dependencies {
    constraints {
      for (name in
        listOf(
          "bouncycastle-bcprov",
          "bouncycastle-bcpkix",
          "commons-lang3",
          "guava",
          "httpclient",
        )) {
        add("androidLintTool", catalog.findLibrary(name).get()) {
          because("fixes the known vulnerabilities of the version that lint asks for")
        }
      }
    }
  }
  // the same rules for the lint of the Android target and for the one of the plugin above
  val lintRules: Lint.() -> Unit = {
    targetSdk = 37
    abortOnError = true
    warningsAsErrors = true
    // an API that Android lacks at minSdk breaks the build, whatever the default severity is
    error += "NewApi"
  }
  (kotlin as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryExtension>(
    "android"
  ) {
    namespace = "micropolisj.presentation.compose"
    // the Compose libraries need the minor version 37.1
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    minSdk = 35
    lint(lintRules)
  }
  extensions.configure<Lint>("lint", lintRules)
  // lint reads the code the same way on every system and took a minute at the end of the Windows
  // build, so the builds that skip such checks leave it to the CI job "Android check" on Linux
  if (providers.gradleProperty("micropolis.skipPlatformIndependentChecks").isPresent) {
    tasks.configureEach {
      if (name.startsWith("lint")) {
        enabled = false
      }
    }
  }
}

// gradle.lockfile, which the OSV-Scanner reads (docs/BUILD.md). No failOnVersionConflict: the
// Compose libraries bring many AndroidX versions
dependencyLocking { lockAllConfigurations() }

// "allDependencies --write-locks" rewrites every gradle.lockfile
tasks.register<DependencyReportTask>("allDependencies")
