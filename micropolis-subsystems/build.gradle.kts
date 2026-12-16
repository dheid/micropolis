plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(libs.flatlaf)
  api(libs.guava)
  api(project(":micropolis-foundation"))
  testImplementation(project(":micropolis-gameplay"))
  testImplementation(project(":micropolis-testing"))
  testImplementation(project(":micropolis-foundation", "testArtifacts"))
}

// the coverage of its own tests when it left the front end module (86.43 %, 2026-12-14); never
// lower
coverageGate { minimumLineCoverage = "0.864".toBigDecimal() }
