// The player JAR, its tests and the SBOM (#725).
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.cyclonedx.gradle.CyclonedxDirectTask
import org.cyclonedx.model.Component

plugins {
  java
  id("com.gradleup.shadow")
  id("org.cyclonedx.bom")
}

fun property(name: String) = providers.gradleProperty(name).get()

val jarName = "micropolis-$version.jar"
val rootBuild = isolated.rootProject.projectDirectory.dir("build")
val commit = gitCommit()

val playerJar =
  tasks.named<ShadowJar>("shadowJar") {
    destinationDirectory = rootBuild.dir("libs")
    archiveFileName = jarName
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    // 85 MB per entry, and the commit in the manifest makes the key new with every commit, so the
    // entries are hardly ever used again; up-to-date checks still work
    outputs.cacheIf { false }

    exclude("module-info.class", "META-INF/versions/*/module-info.class")
    // only the Kotlin compiler reads them; the Shadow transformer warned 46 times about their
    // duplicates
    exclude("META-INF/*.kotlin_module")
    // duplicates have to reach the transformers; any other one is dropped
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    val merged = listOf("META-INF/LICENSE", "META-INF/LICENSE.txt", "META-INF/NOTICE")
    filesNotMatching(merged + "META-INF/services/**") {
      duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
    // SLF4J finds its backend there; without it the game logs nothing
    mergeServiceFiles()
    // the licenses and notices of all libraries stay in the JAR, one after the other
    merged.forEach { append(it) }
    // the own license and notice, apart from the appended ones of the libraries
    from(listOf("../LICENSE", "../NOTICE")) { into("META-INF/licenses/micropolis") }
    // "provided" scope: annotations, which the game does not need at run time
    dependencies { exclude(dependency("org.jspecify:jspecify:.*")) }

    val name = property("projectName")
    val projectVersion = version.toString()
    val vendor = property("projectVendor")
    val url = property("projectUrl")
    val release = "21"
    manifest {
      attributes(
        "Main-Class" to "micropolisj.Micropolis",
        "Created-By" to "Gradle ${gradle.gradleVersion}",
        // without it Java ignores the classes the Kotlin and Compose libraries have for newer Java
        // versions
        "Multi-Release" to "true",
        // Skia (Skiko) loads its native library; Java 24 and later warn without it
        "Enable-Native-Access" to "ALL-UNNAMED",
        "Implementation-Title" to name,
        "Implementation-Version" to projectVersion,
        "Implementation-Vendor" to vendor,
        "Implementation-URL" to url,
        "Specification-Title" to name,
        "Specification-Version" to projectVersion,
        "Specification-Vendor" to vendor,
        "Bundle-Description" to property("projectDescription"),
        "Bundle-DocURL" to url,
        "Bundle-License" to property("projectLicense"),
        "SCM-Url" to property("projectScmUrl"),
        "Java-Version" to release,
        "Build-Jdk-Spec" to release,
      )
    }
    // only known in a checkout or if given; read while the task runs, because a value read here
    // would make the configuration cache useless after every commit
    val built = commit
    inputs.property("commit", built.map { "${it.revision} ${it.time}" }.orElse(""))
    doFirst {
      built.orNull?.let {
        manifest.attributes("SCM-Revision" to it.revision, "Build-Time" to it.time)
      }
    }
  }

// the tests of the built JAR, apart from "test", which runs before the JAR exists
val jarTest =
  tasks.register<Test>("jarTest") {
    description = "Tests the built player JAR."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    include("**/ShadedJar*Test*")
    inputs.file(playerJar.flatMap { it.archiveFile }).withPathSensitivity(PathSensitivity.NONE)
    // relative to the module, where the tests run, so that the cache key holds no checkout path
    systemProperty("micropolis.jar", "../build/libs/$jarName")
  }

tasks.check { dependsOn(jarTest) }

// only what the game needs at run time, so no compile-only and test dependencies
tasks.named<CyclonedxDirectTask>("cyclonedxDirectBom") {
  includeConfigs = listOf("runtimeClasspath")
  projectType = Component.Type.APPLICATION
  componentName = "micropolis"
  jsonOutput = rootBuild.file("libs/micropolis-$version.cdx.json")
  xmlOutput.unsetConvention()
}
