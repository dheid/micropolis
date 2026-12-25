plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

// The Compose libraries are not modules (their JARs split packages), so this module is on the class
// path, with no module-info.java (#806, docs/MIGRATION.md "Window module and ComposePanel"). The
// other modules stay JPMS modules.
java { modularity.inferModulePath = false }

dependencies {
  implementation(project(":micropolis-presentation-compose"))
  // the runtime of every system: one gradle.lockfile must hold on all CI systems, and the player
  // JAR carries the natives of all of them (#807); the compose extension needs the Compose plugin,
  // which a Java module does not apply
  implementation(libs.compose.desktop.linux.x64)
  implementation(libs.compose.desktop.linux.arm64)
  implementation(libs.compose.desktop.macos.x64)
  implementation(libs.compose.desktop.macos.arm64)
  implementation(libs.compose.desktop.windows.x64)
  api(project(":micropolis-presentation-client"))
  api(project(":micropolis-gameplay"))
  api(project(":micropolis-foundation"))
  api(libs.guava)
  // GetSystemPowerStatus of Windows; the FFM API of the JDK is a preview in Java 21
  implementation(libs.jna)
  // decodes the MP3 of the music in pure Java (docs/LIBRARIES.md)
  implementation(libs.jlayer)
  // javac reads the Jackson annotations of the client's records that the window passes on
  compileOnly(libs.jackson.databind)
  testCompileOnly(libs.jackson.databind)
  testImplementation(project(":micropolis-testing"))
  testImplementation(testFixtures(project(":micropolis-foundation")))
  testImplementation(testFixtures(project(":micropolis-presentation-client")))
}

// files of other directories that tests read, so that a change to them runs the tests again
tasks.test {
  inputs
    .files(
      "../packaging/linux/Micropolis.desktop",
      "../micropolis-presentation-client/src/main/resources/strings",
    )
    .withPathSensitivity(PathSensitivity.RELATIVE)
}

// the window and the adapters around it, which only wire (AGENTS.md 5.4a), and the subsystems
// below it: 62.2 % since MainWindowTest builds the window with a fake GameWindow; before that, 31.8
// % after the subsystems joined the module (#842); 17.7 % after the menus and
// the keys moved to the client with their Compose port (#839); 37.3 % after the
// controllers of the large map moved to the client with its Compose port (#833, maintainer
// decision); 47.3 % after the game,
// menu and secret classes and the settings actions moved to the client (#595, #599); 52.9 % after
// SettingsActions moved to the client (#599); 53.5 % after SimulationLoop and IdlePause moved to
// the client (#597); 56.8 % after ToolController moved to the client (#598); 59.79 % after
// CityFiles and AutosaveRestore moved (#592), whose dialogs need a display; 62.63 % before; the
// subsystems have their own, higher gate
coverageGate { minimumLineCoverage = "0.62".toBigDecimal() }

// the game reads and writes the folder of the player, which no test may touch
tasks.test { systemProperty("micropolis.home", "build/test-home") }
