// Coverage gate of a module (#722).
plugins {
  java
  jacoco
}

val libs = the<VersionCatalogsExtension>().named("libs")

jacoco { toolVersion = libs.findVersion("jacoco").get().requiredVersion }

// every module sets its gate in its build.gradle.kts; without one the verification fails
val coverageGate = extensions.create<CoverageGate>("coverageGate")

// CI writes the reports in every build, a local build only when asked for jacocoTestReport, because
// the gate does not need them (docs/BUILD.md)
val ci = providers.environmentVariable("CI").isPresent

val report =
  tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.test)
    // CI uploads the CSV files and nobody opens the pages there
    reports {
      xml.required = true
      csv.required = true
      html.required = !ci
    }
  }

val verification =
  tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    dependsOn(tasks.test)
    violationRules {
      rule {
        element = "BUNDLE"
        limit {
          counter = "LINE"
          value = "COVEREDRATIO"
          minimum = coverageGate.minimumLineCoverage.get()
        }
      }
    }
  }

tasks.check {
  dependsOn(verification)
  if (ci) dependsOn(report)
}
