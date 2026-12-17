plugins { `kotlin-dsl` }

val libs = the<VersionCatalogsExtension>().named("libs")

// the plugins that the convention plugins apply. The Android Gradle Plugin is here only so that it
// shares the class loader with the Kotlin plugin; applied from another one, AGP 9 fails with
// NoClassDefFoundError (BaseVariant) in micropolis-android-check
dependencies {
  for (name in
    listOf(
      "android-gradle-plugin",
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

// the Android Gradle Plugin brings bcprov 1.80.2 (GHSA-9pwp-9qqc-pr26, GHSA-qp49-qgx5-5m26)
dependencies {
  constraints {
    implementation(libs.findLibrary("bouncycastle-bcprov").get()) {
      because("fixes GHSA-9pwp-9qqc-pr26 and GHSA-qp49-qgx5-5m26 of the version AGP asks for")
    }
  }
}
