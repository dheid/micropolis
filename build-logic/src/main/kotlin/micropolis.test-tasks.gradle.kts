// Configuration of the Test tasks (JUnit Platform, forks, heap, JVM arguments, headless, logging)
// for every module with tests (#721, #770). It applies no plugin, because the Java modules get the
// java plugin from micropolis.testing and the Kotlin Multiplatform module rejects it.
import java.time.Duration
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension

// JAZZER_FUZZ=1 fuzzes instead of replaying the seeds (AGENTS.md 5.4)
val fuzzing = providers.environmentVariable("JAZZER_FUZZ").isPresent

// The Windows job of CI sets it: ArchUnit reads the compiled classes, which are the same on every
// system, so the Linux build checks the architecture for all (docs/BUILD.md, "Gradle CI caches").
val skipPlatformIndependentChecks =
  providers.gradleProperty("micropolis.skipPlatformIndependentChecks").isPresent

// relative to the module directory, where the tests run, so that the cache key holds no checkout
// path
val loggingConfiguration = "../gradle/test-logging.properties"

// The one font of the tests on Linux, the same on a desktop as in CI. Other systems do not read it.
val fontConfiguration = "../gradle/test-fonts.conf"

// The commit hash in the gameplay module's build.properties changes with every commit. No test
// depends on it, so it stays out of the cache keys of the tests; otherwise the tests of gameplay
// and
// of every module above it would never come from the build cache (docs/BUILD.md, "Gradle CI
// caches").
normalization {
  runtimeClasspath { properties("**/build.properties") { ignoreProperty("build") } }
}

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
  // Most test JVMs end before code compiled by C2 pays off: in the client module C2 took more CPU
  // time than the tests. The modules that simulate for years turn it on again.
  jvmArgs(WITHOUT_C2)
  // Jazzer attaches an agent, loads a native library and uses Unsafe; allow this without warnings.
  // A JVM that runs out of memory leaves a heap dump in the build directory.
  jvmArgs(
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
  // absolute, because fontconfig looks up a relative path in its own directory; the environment is
  // no input of the task, so the path stays out of the cache key
  environment("FONTCONFIG_FILE", file(fontConfiguration).canonicalPath)
  inputs.file(fontConfiguration).withPathSensitivity(PathSensitivity.RELATIVE)
  // ArchUnit logs through SLF4J; without a provider SLF4J warns on every test run
  systemProperty("slf4j.internal.verbosity", "ERROR")
  // Jazzer's hooks only help while fuzzing; replaying the seeds, they slow the fuzz tests down
  systemProperty("jazzer.hooks", fuzzing.toString())
  // lets --tests pick a class of one module
  filter.isFailOnNoMatchingTests = false
  testLogging {
    // Gradle counts the test it stopped at the time limit of the task as skipped
    events("failed", "skipped")
    exceptionFormat = TestExceptionFormat.FULL
  }
  if (fuzzing) {
    // every fuzzing run searches new inputs, so an earlier result never stands in for it
    outputs.upToDateWhen { false }
    outputs.cacheIf { false }
  } else {
    // A test that hangs fails instead of looking like a slow build (docs/BUILD.md, "Tests that
    // hang"). JUnit interrupts it; the limit of the task ends the ones that ignore that.
    systemProperty("junit.jupiter.execution.timeout.default", "5 m")
    systemProperty("junit.jupiter.execution.timeout.mode", "disabled_on_debug")
    timeout = Duration.ofMinutes(10)
  }
}

// Only the classes of the game count for the coverage; without this the agent also rewrites every
// class of Compose, Kotlin, Guava and ArchUnit, in each test JVM anew (docs/BUILD.md).
pluginManager.withPlugin("jacoco") {
  tasks.withType<Test>().configureEach {
    extensions.configure<JacocoTaskExtension> { includes = listOf("micropolisj.*") }
  }
}

/** Passes the absolute heap dump path without making it part of the cache key. */
abstract class HeapDumpPath : CommandLineArgumentProvider {
  @get:Internal abstract val directory: DirectoryProperty

  override fun asArguments() = listOf("-XX:HeapDumpPath=${directory.get().asFile}")
}
