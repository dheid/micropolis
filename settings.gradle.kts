pluginManagement { includeBuild("build-logic") }

// replaces the enforcer's requireJavaVersion. Writing lock files only resolves dependencies, and
// Dependabot does that on an older JDK (docs/BUILD.md)
require(
  gradle.startParameter.isWriteDependencyLocks || JavaVersion.current() >= JavaVersion.VERSION_25
) {
  "Micropolis needs JDK 25 or later to build, but Gradle runs on JDK ${JavaVersion.current()}. Set JAVA_HOME to a JDK 25."
}

dependencyResolutionManagement {
  repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
  repositories { mavenCentral() }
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
  "micropolis-distribution",
)
