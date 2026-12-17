// Tests of a module (#721).
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins { java }

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
  for (name in
    listOf(
      "junit-jupiter-api",
      "junit-jupiter-params",
      "jazzer-junit",
      "assertj-core",
      "archunit",
    )) {
    testImplementation(libs.findLibrary(name).get())
  }
  // jazzer-junit asks for an older launcher, which does not match the Jupiter engine
  for (name in listOf("junit-jupiter-engine", "junit-platform-launcher")) {
    testRuntimeOnly(libs.findLibrary(name).get())
  }
}

// JAZZER_FUZZ=1 fuzzes instead of replaying the seeds (AGENTS.md 5.4)
val fuzzing = providers.environmentVariable("JAZZER_FUZZ").isPresent

// The Windows job of CI sets it: ArchUnit reads the compiled classes, which are the same on every
// system, so the Linux build checks the architecture for all (docs/BUILD.md, "Gradle CI caches").
val skipPlatformIndependentChecks =
  providers.gradleProperty("micropolis.skipPlatformIndependentChecks").isPresent

// relative to the module directory, where the tests run, so that the cache key holds no checkout
// path
val loggingConfiguration = "../gradle/test-logging.properties"

tasks.withType<Test>().configureEach {
  useJUnitPlatform()
  // useModulePath=false
  modularity.inferModulePath = false
  maxParallelForks = 4
  // Gradle limits test JVMs to 512 MB, Surefire leaves the default of a quarter of the memory
  maxHeapSize = "2g"
  if (skipPlatformIndependentChecks) {
    filter {
      excludeTestsMatching("*ArchitectureTest")
      excludeTestsMatching("*.PackageStructureTest")
    }
  }
  // those run after the player JAR exists, as "jarTest"
  if (name == "test") {
    exclude("**/ShadedJar*Test*")
  }
  // Jazzer attaches an agent, loads a native library and uses Unsafe; allow this without warnings.
  // -Xshare:off is not for speed: Jazzer appends to the bootstrap class path, which warns with
  // class
  // data sharing. A JVM that runs out of memory leaves a heap dump in the build directory.
  jvmArgs(
    "-Xshare:off",
    "-XX:+EnableDynamicAgentLoading",
    "--enable-native-access=ALL-UNNAMED",
    "--sun-misc-unsafe-memory-access=allow",
    "-XX:+HeapDumpOnOutOfMemoryError",
  )
  jvmArgumentProviders.add(
    objects.newInstance<HeapDumpPath>().apply { directory = layout.buildDirectory }
  )
  systemProperty("java.awt.headless", "true")
  systemProperty("java.util.logging.config.file", loggingConfiguration)
  inputs.file(loggingConfiguration).withPathSensitivity(PathSensitivity.RELATIVE)
  // ArchUnit logs through SLF4J; without a provider SLF4J warns on every test run
  systemProperty("slf4j.internal.verbosity", "ERROR")
  // Jazzer's hooks only help while fuzzing; replaying the seeds, they slow the fuzz tests down
  systemProperty("jazzer.hooks", fuzzing.toString())
  // lets --tests pick a class of one module
  filter.isFailOnNoMatchingTests = false
  testLogging {
    events("failed")
    exceptionFormat = TestExceptionFormat.FULL
  }
  // every fuzzing run searches new inputs, so an earlier result never stands in for it
  if (fuzzing) {
    outputs.upToDateWhen { false }
    outputs.cacheIf { false }
  }
}

/** Passes the absolute heap dump path without making it part of the cache key. */
abstract class HeapDumpPath : CommandLineArgumentProvider {
  @get:Internal abstract val directory: DirectoryProperty

  override fun asArguments() = listOf("-XX:HeapDumpPath=${directory.get().asFile}")
}
