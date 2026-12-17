plugins {
  `java-test-fixtures`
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
  testFixturesImplementation(project(":micropolis-gameplay"))
  testFixturesImplementation(libs.junit.platform.launcher)
  testImplementation(project(":micropolis-gameplay"))
  testImplementation(project(":micropolis-testing"))
  testImplementation(testFixtures(project(":micropolis-foundation")))
}

// the coverage of its own tests when it left the front end module (86.43 %, 2026-12-14); never
// lower
coverageGate { minimumLineCoverage = "0.864".toBigDecimal() }
