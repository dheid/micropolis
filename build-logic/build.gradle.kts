plugins { `kotlin-dsl` }

val libs = the<VersionCatalogsExtension>().named("libs")

// the plugins that the convention plugins apply
dependencies { implementation(libs.findLibrary("errorprone-gradle").get()) }
