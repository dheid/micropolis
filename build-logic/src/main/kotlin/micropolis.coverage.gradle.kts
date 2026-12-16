// Coverage gate of a module (#722), with the settings of the jacoco-maven-plugin in pom.xml.
plugins {
  java
  jacoco
}

val libs = the<VersionCatalogsExtension>().named("libs")

jacoco { toolVersion = libs.findVersion("jacoco").get().requiredVersion }

// every module sets its gate in its build.gradle.kts; without one the verification fails
val coverageGate = extensions.create<CoverageGate>("coverageGate")

val report =
  tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.test)
    // CI uploads the CSV files
    reports {
      xml.required = true
      csv.required = true
      html.required = true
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

tasks.check { dependsOn(report, verification) }

/** The coverage gate of a module. */
interface CoverageGate {
  val minimumLineCoverage: Property<BigDecimal>
}
