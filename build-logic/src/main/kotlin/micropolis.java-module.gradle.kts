// Compilation of a module (#719, #720).
plugins { `java-library` }

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
  for (name in listOf("lombok", "jspecify")) {
    compileOnly(libs.findLibrary(name).get())
    testCompileOnly(libs.findLibrary(name).get())
  }
}
