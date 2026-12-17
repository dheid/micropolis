plugins { `kotlin-dsl` }

val libs = the<VersionCatalogsExtension>().named("libs")

// the plugins that the convention plugins apply
dependencies {
  for (name in
    listOf(
      "compose-gradle",
      "cyclonedx-gradle",
      "errorprone-gradle",
      "jgit",
      "kotlin-compose-gradle",
      "kotlin-gradle",
      "shadow-gradle",
      "spotbugs-gradle",
      "spotless-gradle",
    )) {
    implementation(libs.findLibrary(name).get())
  }
}
