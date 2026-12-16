// PMD and SpotBugs (#723), with the settings of maven-pmd-plugin and spotbugs-maven-plugin in
// pom.xml.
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

// only the main code, as Maven
tasks.named("spotbugsTest") { enabled = false }

tasks.withType<SpotBugsTask>().configureEach { reports.create("html") { required = true } }

// as Maven's analysis.phase: a finding fails the build before the tests of the module run; no
// dependency, so that "test" alone analyzes nothing
tasks.withType<Test>().configureEach {
  mustRunAfter(tasks.withType<Pmd>(), tasks.withType<SpotBugsTask>())
}
