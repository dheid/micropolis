// Compilation of a module (#719, #720).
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

// the -Xep:<check>:ERROR flags, in the same order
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

// -Pmicropolis.fix: Error Prone writes the fixes of these checks into the sources instead of
// failing,
// because they are mechanical and broken often, and each finding costs another build. It runs no
// other check then, NullAway included, so a red-phase stub compiles too.
val automaticFixes =
  listOf(
    "BooleanParameter",
    "MethodCanBeStatic",
    "MissingOverride",
    "UnnecessarilyFullyQualified",
  )
val isFixing = providers.gradleProperty("micropolis.fix").isPresent

if (
  isFixing && gradle.startParameter.taskNames.any { it.endsWith("build") || it.endsWith("check") }
) {
  throw GradleException(
    "-Pmicropolis.fix skips all other compiler checks, so run the checks without it"
  )
}

tasks.withType<JavaCompile>().configureEach {
  options.release = 21
  options.encoding = "UTF-8"
  // left out: processing (annotations without processor), serial (banned, AGENTS.md section 8),
  // exports and missing-explicit-ctor (internal packages and Lombok make them deliberate)
  options.compilerArgs.addAll(
    listOf("-Xlint:all,-processing,-serial,-exports,-missing-explicit-ctor")
  )
  // a failed compilation writes no fixes
  if (!isFixing) options.compilerArgs.add("-Werror")
  // Lombok uses sun.misc.Unsafe; allowed so that the compiler does not warn
  options.isFork = true
  options.forkOptions.jvmArgs!!.add("--sun-misc-unsafe-memory-access=allow")
  options.forkOptions.jvmArgs!!.add(WITHOUT_C2)
  // the flags of the -Xplugin:ErrorProne argument; the plugin adds -XDcompilePolicy,
  // --should-stop and, forking the compiler, the JDK flags of the build
  options.errorprone {
    // The Windows job of CI turns it off: the Linux build and "Static analysis" check the same
    // code, and it made each compilation on the slower Windows runner take much longer.
    enabled =
      providers
        .gradleProperty("micropolis.skipPlatformIndependentChecks")
        .map { false }
        .orElse(true)
    disableWarningsInGeneratedCode = true
    for (check in errorProneChecks) {
      error(check)
    }
    if (isFixing) {
      errorproneArgs.addAll(
        "-XepPatchChecks:${automaticFixes.joinToString(",")}",
        "-XepPatchLocation:IN_PLACE",
      )
    }
    option("NullAway:OnlyNullMarked", "true")
    option("NullAway:JSpecifyMode", "true")
  }
}

// fails on version conflicts, only for the class paths of the module; the directly declared version
// wins over the transitive ones, which forcing it does here.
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
  ) +
    // the versions that the Compose libraries of the window module disagree on (#806): a
    // constraint does not satisfy failOnVersionConflict, so the highest of each is forced
    libs.findBundle("compose-conflicts").get().get().map {
      "${it.module}:${it.versionConstraint.requiredVersion}"
    }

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

// the test fakes that other modules use live in the source set testFixtures of the module (#732)
pluginManager.withPlugin("java-test-fixtures") {
  dependencies {
    for (name in listOf("lombok", "jspecify")) {
      "testFixturesCompileOnly"(libs.findLibrary(name).get())
    }
    "testFixturesAnnotationProcessor"(libs.findLibrary("lombok").get())
  }
}

// "allDependencies --write-locks" rewrites every gradle.lockfile; "build" resolves too few
tasks.register<DependencyReportTask>("allDependencies")
