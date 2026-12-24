// The sound effects of the modern mode, apart from the client that plays them, for the reasons the
// music has its own module (docs/BUILD.md). It has no code, so it needs none of the checks of the
// other modules, only the formatting of SOURCES.md.
plugins {
  `java-library`
  id("micropolis.formatting")
}

// the player JAR accepts only modules for its Java version
tasks.compileJava { options.release = 21 }
