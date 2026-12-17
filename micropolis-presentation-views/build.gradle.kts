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
  api(project(":micropolis-presentation-client"))
  api(project(":micropolis-gameplay"))
  api(project(":micropolis-subsystems"))
  testFixturesApi(testFixtures(project(":micropolis-presentation-client")))
  testFixturesImplementation(testFixtures(project(":micropolis-subsystems")))
  testImplementation(project(":micropolis-testing"))
  testImplementation(testFixtures(project(":micropolis-presentation-client")))
  testImplementation(testFixtures(project(":micropolis-subsystems")))
}

// the coverage of its own tests when it left the front end module (89.43 %, 2026-12-14); never
// lower
coverageGate { minimumLineCoverage = "0.894".toBigDecimal() }
