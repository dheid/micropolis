plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
  id("micropolis.player-jar")
  `jacoco-report-aggregation`
}

// the MCP SDK pulls older Jackson transitively; the repo's Jackson 3.3.1 wins
configurations.configureEach {
  resolutionStrategy {
    force(
      "tools.jackson.core:jackson-databind:3.3.1",
      "tools.jackson.core:jackson-core:3.3.1",
      "tools.jackson.dataformat:jackson-dataformat-yaml:3.3.1",
      "com.fasterxml.jackson.core:jackson-annotations:2.23",
    )
  }
}

dependencies {
  api(project(":micropolis-presentation-painter"))
  api(project(":micropolis-presentation-client"))
  api(project(":micropolis-gameplay"))
  api(project(":micropolis-foundation"))
  api(project(":micropolis-presentation-window"))
  api(project(":micropolis-presentation-playtest"))
  api(project(":micropolis-presentation-mcp"))
  // only here, so that a new piece of music makes no test result of another module useless
  runtimeOnly(project(":micropolis-music"))
  runtimeOnly(project(":micropolis-sounds"))
  // the player JAR logs through java.util.logging: the client uses SLF4J, because Android has no
  // System.Logger
  runtimeOnly(libs.slf4j.jdk14)
  testImplementation(project(":micropolis-testing"))
  jacocoAggregation(project(":micropolis-presentation-compose"))
  // the architecture tests read the JVM classes of the Compose module, which reaches this module
  // only at run time through the window; ArchUnit reads bytecode only, so the many conflicting
  // versions of the Compose libraries stay out of the locked test class path
  testImplementation(project(":micropolis-presentation-compose")) { isTransitive = false }
}

// the module has no code of its own
coverageGate { minimumLineCoverage = "0.90".toBigDecimal() }

// every test here checks the architecture and each JVM reads all classes of the game first, which
// takes longer than the checks themselves, so four forks would only do the same work four times
tasks.named<Test>("test") {
  maxParallelForks = 1
  // ModernSoundsSourcesTest reads the sounds and the scripts that make them
  inputs
    .files(
      fileTree("../micropolis-sounds/src/main/resources/sounds"),
      fileTree("../tools/sounds") { include("**/*.py") },
    )
    .withPathSensitivity(PathSensitivity.RELATIVE)
}

// coverage of all modules together, from the tests of each module
// the report that jacoco-report-aggregation creates for the test suite
// a local build writes it only when asked for (docs/BUILD.md)
if (providers.environmentVariable("CI").isPresent) {
  tasks.check { dependsOn("testCodeCoverageReport") }
}

tasks.named<JacocoReport>("testCodeCoverageReport") { reports.csv.required = true }

// no code of its own, only module-info
tasks.named("spotbugsMain") { enabled = false }

tasks.named("pmdMain") { enabled = false }
