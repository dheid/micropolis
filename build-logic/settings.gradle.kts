dependencyResolutionManagement {
  repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
  repositories {
    mavenCentral()
    gradlePluginPortal()
    // only the Android Gradle Plugin comes from here
    google {
      content { includeGroupByRegex("com[.]android.*|com[.]google[.]android.*|androidx.*") }
    }
  }
  versionCatalogs { create("libs") { from(files("../gradle/libs.versions.toml")) } }
}

rootProject.name = "build-logic"
