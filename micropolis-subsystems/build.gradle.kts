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
  api(project(":micropolis-foundation"))
  testImplementation(project(":micropolis-gameplay"))
  testImplementation(project(":micropolis-testing"))
  testImplementation(testFixtures(project(":micropolis-foundation")))
}

// the measured ratio after the Swing look and the Java2D map renderer left with #842 (69.69 %;
// what is left are the adapters to the sound card, the browser, the taskbar and the X11 tools,
// which need the real system), as the window gate after the Compose ports (#833, #839); 86.43 %
// when it left the front end module (2026-12-14)
coverageGate { minimumLineCoverage = "0.696".toBigDecimal() }
