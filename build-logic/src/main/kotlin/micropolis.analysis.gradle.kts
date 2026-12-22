// PMD and SpotBugs (#723).
import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsTask

plugins {
  java
  pmd
  id("com.github.spotbugs")
}

val libs = the<VersionCatalogsExtension>().named("libs")

// PMD analyzes the main and the test code, as includeTests does
pmd {
  toolVersion = libs.findVersion("pmd").get().requiredVersion
  ruleSetFiles = files(rootProject.file("pmd-ruleset.xml"))
  ruleSets = emptyList()
  isConsoleOutput = true
}

spotbugs {
  toolVersion = libs.findVersion("spotbugs").get().requiredVersion
  effort = Effort.MAX
  reportLevel = Confidence.LOW
  excludeFilter = rootProject.file("spotbugs-baseline.xml")
}

// only the main code (AGENTS.md section 3); the test fixtures are test code too
tasks.withType<SpotBugsTask>().configureEach { enabled = name == "spotbugsMain" }

tasks.withType<SpotBugsTask>().configureEach {
  jvmArgs.add(WITHOUT_C2)
  reports.create("html") { required = true }
  // one line per finding, for quick-check.sh
  reports.create("text") { required = true }
}

// a finding fails the build before the tests of the module run; no
// dependency, so that "test" alone analyzes nothing
tasks.withType<Test>().configureEach {
  mustRunAfter(tasks.withType<Pmd>(), tasks.withType<SpotBugsTask>())
}
