plugins {
  id("micropolis.java-module")
  id("micropolis.testing")
  id("micropolis.coverage")
  id("micropolis.analysis")
  id("micropolis.formatting")
}

dependencies {
  api(libs.archunit)
}

tasks.jar { manifest { attributes("Automatic-Module-Name" to "micropolis.testing") } }
