plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(libs.guava)
  api(project(":micropolis-gameplay"))
  api(project(":micropolis-subsystems"))
  api(project(":micropolis-presentation-views"))
  implementation(project(":micropolis-presentation-client"))
  api(project(":micropolis-presentation-playtest"))
  testImplementation(project(":micropolis-testing"))
}

// the coverage the painter had inside the front end module (96.7 %, 2026-12-14); never lower
coverageGate { minimumLineCoverage = "0.967".toBigDecimal() }
