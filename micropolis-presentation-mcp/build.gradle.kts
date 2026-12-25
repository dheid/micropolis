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
  api(libs.mcp.sdk)
  implementation(project(":micropolis-presentation-playtest"))
  testImplementation(project(":micropolis-testing"))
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

// the bridge and the tools are thin adapters; a gate set at first production code, never lower
coverageGate { minimumLineCoverage = "0.80".toBigDecimal() }
