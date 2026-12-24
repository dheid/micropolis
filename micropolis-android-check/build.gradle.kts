// Compiles foundation, gameplay and client for Android and lints them against the minimum
// version (#733). Never shipped: it has no code of its own and only reads the sources of the
// three modules, so that the later Android app can use them unchanged.
plugins { id("com.android.application") }

val checkedModules =
  listOf("micropolis-foundation", "micropolis-gameplay", "micropolis-presentation-client")

// module-info.java is no Android source and would make the compiler read the sources as modules
val checkedJava =
  tasks.register<Sync>("copyCheckedJava") {
    for (module in checkedModules) {
      from(rootProject.file("$module/src/main/java"))
    }
    exclude("module-info.java")
    into(layout.buildDirectory.dir("checked/java"))
  }

// the engine's filtered resources are the same files, only without the version placeholders filled
val checkedResources =
  tasks.register<Sync>("copyCheckedResources") {
    for (module in checkedModules) {
      from(rootProject.file("$module/src/main/resources"))
      from(rootProject.file("$module/src/main/resources-filtered"))
    }
    into(layout.buildDirectory.dir("checked/resources"))
  }

android {
  namespace = "de.daniel_heid.micropolis.androidcheck"
  compileSdk = 37
  defaultConfig {
    applicationId = "de.daniel_heid.micropolis.androidcheck"
    minSdk = 35
    targetSdk = 37
    versionCode = 1
    versionName = "check"
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    isCoreLibraryDesugaringEnabled = true
  }
  lint {
    targetSdk = 37
    abortOnError = true
    // an API that Android lacks at minSdk breaks the build, whatever the default severity is
    error += "NewApi"
    // assembleRelease would run lintVitalRelease, a subset of the checks that lintRelease runs
    // anyway, and its analysis took about 12 s of every CI run
    checkReleaseBuilds = false
  }
  sourceSets.named("main") {
    java.directories.add("build/checked/java")
    resources.directories.add("build/checked/resources")
  }
}

// preBuild comes before every compile and lint task of the Android plugin
tasks.named("preBuild") { dependsOn(checkedJava, checkedResources) }

dependencies {
  // Gradle picks guava-android here through Guava's module metadata
  api(libs.guava)
  api(libs.slf4j.api)
  api(libs.jackson.databind)
  api(libs.jgrapht.core)
  compileOnly(libs.jspecify)
  compileOnly(libs.lombok)
  annotationProcessor(libs.lombok)
  coreLibraryDesugaring(libs.desugar.jdk.libs)
}


