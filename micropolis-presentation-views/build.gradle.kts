plugins {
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
  testImplementation(project(":micropolis-testing"))
  testImplementation(project(":micropolis-presentation-client", "testArtifacts"))
  testImplementation(project(":micropolis-subsystems", "testArtifacts"))
}
