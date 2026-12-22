/**
 * Leaves the C2 compiler out of a JVM of the build (javac with Error Prone, SpotBugs, most tests).
 * Such a JVM does little work per method, so C2 took more CPU time than it saved: SpotBugs and the
 * compilers need a quarter to a third of the CPU time without it and take about as long
 * (docs/BUILD.md).
 */
const val WITHOUT_C2 = "-XX:TieredStopAtLevel=1"

/**
 * For tests that simulate a city for years, which is hot code: C2 compiles only what runs ten times
 * as often as by default. With the default thresholds it took more CPU time than the tests
 * themselves. The last flag of a kind wins, so these follow [WITHOUT_C2] of micropolis.test-tasks.
 */
val C2_FOR_HOT_CODE =
  listOf(
    "-XX:TieredStopAtLevel=4",
    "-XX:Tier4InvocationThreshold=50000",
    "-XX:Tier4MinInvocationThreshold=6000",
    "-XX:Tier4CompileThreshold=150000",
    "-XX:Tier4BackEdgeThreshold=400000",
  )

/**
 * For the modules with a `FuzzTest`: Jazzer appends to the bootstrap class path, and with class data
 * sharing the JVM then prints a warning, which fails CI. The JVMs of all other tests start faster
 * with it.
 */
const val WITHOUT_CLASS_DATA_SHARING = "-Xshare:off"
