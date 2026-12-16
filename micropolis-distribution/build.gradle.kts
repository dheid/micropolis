plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
  id("micropolis.player-jar")
}

dependencies {
  api(project(":micropolis-presentation-painter"))
  api(project(":micropolis-presentation-client"))
  api(project(":micropolis-gameplay"))
  api(project(":micropolis-foundation"))
  api(project(":micropolis-presentation-window"))
  api(project(":micropolis-subsystems"))
  api(project(":micropolis-presentation-views"))
  api(project(":micropolis-presentation-playtest"))
  // the player JAR logs through java.util.logging: the client uses SLF4J, because Android has no System.Logger
  runtimeOnly(libs.slf4j.jdk14)
  testImplementation(project(":micropolis-testing"))
}
