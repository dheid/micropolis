// Compilation of a module (#719, #720), with the settings of the maven-compiler-plugin in pom.xml.
plugins { `java-library` }

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
  for (name in listOf("lombok", "jspecify")) {
    compileOnly(libs.findLibrary(name).get())
    testCompileOnly(libs.findLibrary(name).get())
  }
  annotationProcessor(libs.findLibrary("lombok").get())
  testAnnotationProcessor(libs.findLibrary("lombok").get())
}

tasks.withType<JavaCompile>().configureEach {
  options.release = 21
  options.encoding = "UTF-8"
  // left out: processing (annotations without processor), serial (banned, AGENTS.md section 8),
  // exports and missing-explicit-ctor (internal packages and Lombok make them deliberate)
  options.compilerArgs.addAll(
    listOf("-Xlint:all,-processing,-serial,-exports,-missing-explicit-ctor", "-Werror")
  )
}

// replaces the enforcer's dependencyConvergence, only for the class paths of the module. Maven lets
// the directly declared version win over the transitive ones; forcing it does the same here.
val junit = libs.findVersion("junit").get().requiredVersion
val declaredVersions =
  listOf(
    "org.jspecify:jspecify:${libs.findVersion("jspecify").get().requiredVersion}",
    "org.junit.jupiter:junit-jupiter-api:$junit",
    "org.junit.jupiter:junit-jupiter-params:$junit",
    "org.junit.platform:junit-platform-commons:$junit",
    "org.junit.platform:junit-platform-launcher:$junit",
  )

for (classPath in
  listOf("compileClasspath", "runtimeClasspath", "testCompileClasspath", "testRuntimeClasspath")) {
  configurations.named(classPath) {
    resolutionStrategy {
      failOnVersionConflict()
      force(declaredVersions)
    }
  }
}

// the test classes that other modules use, like Maven's test JARs, until test fixtures replace them (#732)
val testJar =
  tasks.register<Jar>("testJar") {
    archiveClassifier = "tests"
    from(sourceSets.test.map { it.output })
  }

configurations.consumable("testArtifacts")

artifacts.add("testArtifacts", testJar)

// "build" runs the test task, which finds no JUnit 6 tests before #721 configures it; remove with #721
tasks.withType<Test>().configureEach { failOnNoDiscoveredTests = false }
