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
}

// the coverage of its own tests when it left the engine (98.91 %, 2026-12-15); never lower
coverageGate { minimumLineCoverage = "0.989".toBigDecimal() }
