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
