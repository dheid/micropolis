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

// Maven filters the same file, so its placeholder stays; the commit hash is filled by #725
tasks.processResources {
  val projectVersion = version.toString()
  inputs.property("version", projectVersion)
  filesMatching("build.properties") {
    filter { line: String -> line.replace("\${project.version}", projectVersion) }
  }
}

// the simulation keeps a higher bar than the front end: all its packages together
coverageGate { minimumLineCoverage = "0.975".toBigDecimal() }
