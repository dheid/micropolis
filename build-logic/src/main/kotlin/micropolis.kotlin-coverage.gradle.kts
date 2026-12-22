// Coverage gate of the Kotlin Multiplatform module (#774). micropolis.coverage applies the java
// plugin, which Kotlin Multiplatform rejects, and uses the task "test", which the module lacks:
// here the same reports and the same gate read the task "jvmTest".
plugins { jacoco }

val libs = the<VersionCatalogsExtension>().named("libs")

jacoco { toolVersion = libs.findVersion("jacoco").get().requiredVersion }

// every module sets its gate in its build.gradle.kts; without one the verification fails
val coverageGate = extensions.create<CoverageGate>("coverageGate")

val jvmTest = tasks.named("jvmTest")

val classes = layout.buildDirectory.dir("classes/kotlin/jvm/main")
val sources = files("src/commonMain/kotlin", "src/jvmMain/kotlin")

// as in micropolis.coverage: a local build writes no report unless asked for
val ci = providers.environmentVariable("CI").isPresent

val report =
  tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Coverage report of the JVM tests"
    dependsOn(jvmTest)
    executionData(layout.buildDirectory.file("jacoco/jvmTest.exec"))
    classDirectories.setFrom(classes)
    sourceDirectories.setFrom(sources)
    // CI uploads the CSV files and nobody opens the pages there
    reports {
      xml.required = true
      csv.required = true
      html.required = !ci
    }
  }

val verification =
  tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    group = "verification"
    description = "Fails if the line coverage of the JVM tests is below the coverageGate"
    dependsOn(jvmTest)
    executionData(layout.buildDirectory.file("jacoco/jvmTest.exec"))
    classDirectories.setFrom(classes)
    sourceDirectories.setFrom(sources)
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

tasks.named("check") {
  dependsOn(verification)
  if (ci) dependsOn(report)
}
