plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(libs.archunit)
}

tasks.jar { manifest { attributes("Automatic-Module-Name" to "micropolis.testing") } }

// test tools: the architecture helpers are exercised by the tests of the other modules
coverageGate { minimumLineCoverage = "0".toBigDecimal() }
