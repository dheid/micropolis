package micropolisj.presentation.playtest.answer;

/** The answer of the query tool, in words. */
public record TileReport(
    int x,
    int y,
    String building,
    String density,
    String landValue,
    String crime,
    String pollution,
    String growth,
    boolean powered) {}
