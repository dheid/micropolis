plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

// The Compose libraries are not modules (their JARs split packages), so this module is on the class
// path, with no module-info.java, like the window module (#806, docs/MIGRATION.md "Window module
// and ComposePanel"). The other modules stay JPMS modules.
java { modularity.inferModulePath = false }

dependencies {
  api(libs.guava)
  api(project(":micropolis-gameplay"))
  api(project(":micropolis-presentation-playtest"))
  implementation(project(":micropolis-presentation-compose"))
  implementation(project(":micropolis-presentation-client"))
  // the runtime of every system: one gradle.lockfile must hold on all CI systems, and the player
  // JAR carries the natives of all of them (#807); the compose extension needs the Compose plugin,
  // which a Java module does not apply
  implementation(libs.compose.desktop.linux.x64)
  implementation(libs.compose.desktop.linux.arm64)
  implementation(libs.compose.desktop.macos.x64)
  implementation(libs.compose.desktop.macos.arm64)
  implementation(libs.compose.desktop.windows.x64)
  testImplementation(project(":micropolis-testing"))
}

// three test classes: starting Compose takes a JVM longer than their tests, so they share one
tasks.named<Test>("test") { maxParallelForks = 1 }

// the coverage the painter had inside the front end module (96.7 %, 2026-12-14); never lower
coverageGate { minimumLineCoverage = "0.967".toBigDecimal() }
