package micropolisj.presentation.playtest.answer;

/** A number for each kind of zone; a negative demand means there are too many. */
public record ByZone(int residential, int commercial, int industrial) {

  /** How much more or less each number is than in the other. */
  public ByZone minus(ByZone other) {
    return new ByZone(
        residential - other.residential,
        commercial - other.commercial,
        industrial - other.industrial);
  }
}
