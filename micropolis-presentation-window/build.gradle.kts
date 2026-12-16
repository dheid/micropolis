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
