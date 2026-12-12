package micropolisj.playtest;

/** The answer of the query tool, in words. */
record TileReport(
    int x,
    int y,
    String building,
    String density,
    String landValue,
    String crime,
    String pollution,
    String growth,
    boolean powered) {}
