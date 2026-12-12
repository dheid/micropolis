package micropolisj.playtest;

import java.util.List;

/** The whole state of the city. */
record StatusReport(
    String date,
    int week,
    Difficulty difficulty,
    int funds,
    int population,
    ByZone demand,
    int taxPercent,
    int score,
    List<String> problems,
    int unpowered,
    boolean autoBudget,
    boolean autoBulldoze,
    boolean disasters,
    String mapDigest) {}
