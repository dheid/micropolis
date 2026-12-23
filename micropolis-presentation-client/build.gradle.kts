plugins {
  `java-test-fixtures`
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(libs.guava)
  api(libs.slf4j.api)
  implementation(libs.jackson.databind)
  api(project(":micropolis-gameplay"))
  testImplementation(libs.slf4j.jdk14)
  testImplementation(project(":micropolis-testing"))
  testImplementation(testFixtures(project(":micropolis-foundation")))
}

tasks.processResources { from(rootProject.file("LICENSE")) }

// the coverage its classes had inside the front end module (96.98 %, 2026-12-14); never lower
coverageGate { minimumLineCoverage = "0.969".toBigDecimal() }

tasks.test {
  jvmArgs(WITHOUT_CLASS_DATA_SHARING)
  // MusicSourcesTest checks that the script of every shipped piece exists
  inputs
    .files(rootProject.fileTree("tools/music/pieces") { include("*.py") })
    .withPropertyName("musicScripts")
    .withPathSensitivity(PathSensitivity.RELATIVE)
}
