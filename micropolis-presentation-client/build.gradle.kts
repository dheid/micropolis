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
  api(libs.slf4j.api)
  implementation(libs.jackson.databind)
  implementation(libs.jgrapht.core)
  api(project(":micropolis-gameplay"))
  testImplementation(libs.slf4j.jdk14)
  testImplementation(project(":micropolis-testing"))
  testImplementation(testFixtures(project(":micropolis-foundation")))
}

tasks.processResources {
  from(rootProject.file("LICENSE"))
  // the public keys of the online lists, one copy in the repository; a game without them has no
  // online part, so the files may be missing
  from(rootProject.file("score-server")) {
    include("scores-public.pem", "scores-public-spare.pem")
    into("micropolisj/presentation/client/score/publishing")
  }
}

// the coverage its classes had inside the front end module (96.98 %, 2026-12-14); never lower
coverageGate { minimumLineCoverage = "0.969".toBigDecimal() }

tasks.test { jvmArgs(WITHOUT_CLASS_DATA_SHARING) }
