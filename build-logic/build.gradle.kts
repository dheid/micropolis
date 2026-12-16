plugins { `kotlin-dsl` }

val libs = the<VersionCatalogsExtension>().named("libs")

// the plugins that the convention plugins apply
dependencies {
  for (name in listOf("errorprone-gradle", "spotbugs-gradle", "spotless-gradle")) {
    implementation(libs.findLibrary(name).get())
  }
}
