pluginManagement {
  includeBuild("build-logic")
  repositories {
    gradlePluginPortal()
    // only the Android Gradle Plugin comes from here
    google {
      content { includeGroupByRegex("com[.]android.*|com[.]google[.]android.*|androidx.*") }
    }
  }
}

// replaces the enforcer's requireJavaVersion. Writing lock files only resolves dependencies, and
// Dependabot does that on an older JDK (docs/BUILD.md)
require(
  gradle.startParameter.isWriteDependencyLocks || JavaVersion.current() >= JavaVersion.VERSION_25
) {
  "Micropolis needs JDK 25 or later to build, but Gradle runs on JDK ${JavaVersion.current()}. Set JAVA_HOME to a JDK 25."
}

dependencyResolutionManagement {
  repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
  repositories {
    mavenCentral()
    // the libraries of the Android Gradle Plugin and of lint
    google {
      content {
        includeGroupByRegex(
          "com[.]android.*|com[.]google[.]android.*|androidx.*|com[.]google[.]testing[.]platform"
        )
      }
    }
  }
}

rootProject.name = "micropolis"

include(
  "micropolis-testing",
  "micropolis-foundation",
  "micropolis-gameplay",
  "micropolis-presentation-client",
  "micropolis-presentation-playtest",
  "micropolis-subsystems",
  "micropolis-presentation-views",
  "micropolis-presentation-window",
  "micropolis-presentation-painter",
  "micropolis-presentation-compose",
  "micropolis-distribution",
)

// The Android Gradle Plugin needs an Android SDK, and it prints Gradle deprecation warnings that
// --warning-mode=fail rejects. So the Android parts are applied only when an SDK is present
// (docs/BUILD.md). This is the one detection; projects read it as the extra property
// "androidSdkPresent" (the convention plugin micropolis.kotlin-compose).
val androidSdkPresent =
  !System.getenv("ANDROID_HOME").isNullOrBlank() ||
    !System.getenv("ANDROID_SDK_ROOT").isNullOrBlank() ||
    file("local.properties").let { it.isFile && it.readText().contains("sdk.dir") }

gradle.extra["androidSdkPresent"] = androidSdkPresent

// The module micropolis-android-check also needs a task of it asked for by name.
if (androidSdkPresent && gradle.startParameter.taskNames.any { "micropolis-android-check" in it }) {
  include("micropolis-android-check")
}
