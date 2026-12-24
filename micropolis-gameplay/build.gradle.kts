plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(libs.guava)
  api(project(":micropolis-foundation"))
  testImplementation(project(":micropolis-testing"))
}

sourceSets.main { resources.srcDir("src/main/resources-filtered") }

// the placeholders have dotted names, which expand() cannot fill; without a commit the hash stays
// unfilled
tasks.processResources {
  val projectVersion = version.toString()
  val commit = gitCommit().map { it.abbreviation }.orElse("\${git.commit.id.abbrev}")
  inputs.property("version", projectVersion)
  inputs.property("commit", commit)
  filesMatching("build.properties") {
    filter { line: String ->
      line
        .replace("\${project.version}", projectVersion)
        .replace("\${git.commit.id.abbrev}", commit.get())
    }
  }
}

// the simulation keeps a higher bar than the front end: all its packages together
coverageGate { minimumLineCoverage = "0.975".toBigDecimal() }

// simulating cities for years is hot code, which C2 pays off for
tasks.test {
  // TunableListTest compares the list of the balancing values with the enum
  inputs.file("../docs/MODS.md").withPathSensitivity(PathSensitivity.RELATIVE)
  jvmArgs(C2_FOR_HOT_CODE)
  jvmArgs(WITHOUT_CLASS_DATA_SHARING)
}
