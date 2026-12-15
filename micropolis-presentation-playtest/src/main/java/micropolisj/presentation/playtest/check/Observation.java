package micropolisj.presentation.playtest.check;

import org.jspecify.annotations.Nullable;

/**
 * Something a check saw. {@code place} is where it sits in the game or its code, without anything
 * that differs between runs, so that the same defect is recognized again.
 */
public record Observation(
    Check check,
    String kind,
    String place,
    @Nullable Integer x,
    @Nullable Integer y,
    String detail) {

  static Observation onTile(Check check, String kind, int x, int y, String detail) {
    return new Observation(check, kind, x + "," + y, x, y, detail);
  }

  public static Observation ofCity(Check check, String kind, String detail) {
    return new Observation(check, kind, "", null, null, detail);
  }
}
