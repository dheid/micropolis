// the files outside of the modules are formatted like theirs
plugins { id("micropolis.formatting") }

// CI restores only the compiled build-logic from the build cache; compiling, testing and analyzing
// the game always run anew (docs/BUILD.md)
if (providers.gradleProperty("micropolis.cacheOnlyBuildLogic").isPresent) {
  allprojects {
    tasks.configureEach { outputs.doNotCacheIf("CI runs every task of the game anew") { true } }
  }
}
