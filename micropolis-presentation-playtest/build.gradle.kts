plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(libs.guava)
  api(libs.jackson.databind)
  api(libs.commons.lang3)
  api(libs.picocli)
  api(project(":micropolis-gameplay"))
  implementation(project(":micropolis-presentation-client"))
  testImplementation(project(":micropolis-testing"))
}

// the coverage the playtest had inside the gameplay module (96.89 %, 2026-12-14); never lower
coverageGate { minimumLineCoverage = "0.968".toBigDecimal() }

// simulating cities for years is hot code, which C2 pays off for
tasks.test {
  jvmArgs(C2_FOR_HOT_CODE)
  jvmArgs(WITHOUT_CLASS_DATA_SHARING)
}
