// Tests of a module (#721): the dependencies; the Test tasks are configured by
// micropolis.test-tasks.
plugins {
  java
  id("micropolis.test-tasks")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
  for (name in
    listOf(
      "junit-jupiter-api",
      "junit-jupiter-params",
      "jazzer-junit",
      "assertj-core",
      "archunit",
    )) {
    testImplementation(libs.findLibrary(name).get())
  }
  // jazzer-junit asks for an older launcher, which does not match the Jupiter engine
  for (name in listOf("junit-jupiter-engine", "junit-platform-launcher")) {
    testRuntimeOnly(libs.findLibrary(name).get())
  }
}
