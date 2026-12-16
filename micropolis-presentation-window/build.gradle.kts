plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(project(":micropolis-presentation-client"))
  api(project(":micropolis-gameplay"))
  api(project(":micropolis-subsystems"))
  api(project(":micropolis-presentation-views"))
  testImplementation(project(":micropolis-testing"))
  testImplementation(project(":micropolis-foundation", "testArtifacts"))
  testImplementation(project(":micropolis-presentation-client", "testArtifacts"))
  testImplementation(project(":micropolis-subsystems", "testArtifacts"))
  testImplementation(project(":micropolis-presentation-views", "testArtifacts"))
}

// files of other directories that tests read, so that a change to them runs the tests again
tasks.test {
  inputs
    .files(
      "../packaging/linux/Micropolis.desktop",
      "../micropolis-subsystems/src/main/resources/strings",
      "../micropolis-presentation-client/src/main/resources/strings",
    )
    .withPathSensitivity(PathSensitivity.RELATIVE)
}

// the window and the adapters around it, which only wire (AGENTS.md 5.4a): 47.3 % after the game,
// menu and secret classes and the settings actions moved to the client (#595, #599); 52.9 % after
// SettingsActions moved to the client (#599); 53.5 % after SimulationLoop and IdlePause moved to
// the client (#597); 56.8 % after ToolController moved to the client (#598); 59.79 % after
// CityFiles and AutosaveRestore moved (#592), whose dialogs need a display; 62.63 % before; the
// views and subsystems have their own, higher gates
coverageGate { minimumLineCoverage = "0.472".toBigDecimal() }
