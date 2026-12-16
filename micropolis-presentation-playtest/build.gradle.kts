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
  testImplementation(project(":micropolis-testing"))
}
