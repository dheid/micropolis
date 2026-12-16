// Compilation of a module (#719, #720), with the settings of the maven-compiler-plugin in pom.xml.
import net.ltgt.gradle.errorprone.errorprone

plugins {
  `java-library`
  id("net.ltgt.errorprone")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
  for (name in listOf("lombok", "jspecify")) {
    compileOnly(libs.findLibrary(name).get())
    testCompileOnly(libs.findLibrary(name).get())
  }
  annotationProcessor(libs.findLibrary("lombok").get())
  testAnnotationProcessor(libs.findLibrary("lombok").get())
  errorprone(libs.findLibrary("errorprone-core").get())
  errorprone(libs.findLibrary("nullaway").get())
}

// the -Xep:<check>:ERROR flags of pom.xml, in the same order
val errorProneChecks =
  listOf(
    "NullAway",
    "MethodCanBeStatic",
    "BooleanParameter",
    "DeduplicateConstants",
    "CheckedExceptionNotThrown",
    "DefaultLocale",
    "FieldCanBeStatic",
    "IdentifierName",
    "InconsistentOverloads",
    "InitializeInline",
    "MultiVariableDeclaration",
    "NonFinalStaticField",
    "PrivateConstructorForUtilityClass",
    "UngroupedOverloads",
    "UnnecessarilyFullyQualified",
    "UnnecessaryFinal",
    "UnsafeLocaleUsage",
    "VoidMissingNullable",
    "WildcardImport",
  )

tasks.withType<JavaCompile>().configureEach {
  options.release = 21
  options.encoding = "UTF-8"
  // left out: processing (annotations without processor), serial (banned, AGENTS.md section 8),
  // exports and missing-explicit-ctor (internal packages and Lombok make them deliberate)
  options.compilerArgs.addAll(
    listOf("-Xlint:all,-processing,-serial,-exports,-missing-explicit-ctor", "-Werror")
  )
  // Lombok uses sun.misc.Unsafe; allowed as in .mvn/jvm.config, so that it does not warn
  options.isFork = true
  options.forkOptions.jvmArgs!!.add("--sun-misc-unsafe-memory-access=allow")
  // the flags of the -Xplugin:ErrorProne argument in pom.xml; the plugin adds -XDcompilePolicy,
  // --should-stop and, forking the compiler, the JDK flags that .mvn/jvm.config gives Maven
  options.errorprone {
    disableWarningsInGeneratedCode = true
    for (check in errorProneChecks) {
      error(check)
    }
    option("NullAway:OnlyNullMarked", "true")
    option("NullAway:JSpecifyMode", "true")
  }
}

// replaces the enforcer's dependencyConvergence, only for the class paths of the module. Maven lets
// the directly declared version win over the transitive ones; forcing it does the same here.
val junit = libs.findVersion("junit").get().requiredVersion
val declaredVersions =
  listOf(
    "org.jspecify:jspecify:${libs.findVersion("jspecify").get().requiredVersion}",
    // ArchUnit asks for an older one
    "org.slf4j:slf4j-api:${libs.findVersion("slf4j").get().requiredVersion}",
    "org.junit.jupiter:junit-jupiter-api:$junit",
    "org.junit.jupiter:junit-jupiter-params:$junit",
    "org.junit.platform:junit-platform-commons:$junit",
    "org.junit.platform:junit-platform-launcher:$junit",
  )

for (classPath in
  listOf("compileClasspath", "runtimeClasspath", "testCompileClasspath", "testRuntimeClasspath")) {
  configurations.named(classPath) {
    resolutionStrategy {
      // gradle.lockfile, which the OSV-Scanner reads; it cannot read the version catalog
      activateDependencyLocking()
      failOnVersionConflict()
      force(declaredVersions)
    }
  }
}

// the test classes that other modules use, like Maven's test JARs, until test fixtures replace them
// (#732)
val testJar =
  tasks.register<Jar>("testJar") {
    archiveClassifier = "tests"
    from(sourceSets.test.map { it.output })
  }

configurations.consumable("testArtifacts")

artifacts.add("testArtifacts", testJar)

// "allDependencies --write-locks" rewrites every gradle.lockfile; "build" resolves too few
tasks.register<DependencyReportTask>("allDependencies")
