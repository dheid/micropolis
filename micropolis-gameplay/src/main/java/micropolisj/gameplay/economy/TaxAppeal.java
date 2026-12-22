package micropolisj.gameplay.economy;

/** How a tax rate moves the demand: a bonus for low taxes, a penalty for high ones. */
public final class TaxAppeal {

  // the table of the original game, by tax rate plus game level
  private static final int[] TAX_TABLE = {
    200, 150, 120, 100, 80, 50, 30, 0, -10, -40, -100, -150, -200, -250, -300, -350, -400, -450,
    -500, -550, -600
  };

  private TaxAppeal() {}

  /**
   * What the demand for every kind of zone gains (or, if negative, loses) with each update of the
   * valves at a tax of {@code taxEffect} percent in a city of {@code gameLevel}.
   */
  public static int bonus(int taxEffect, int gameLevel) {
    return TAX_TABLE[Math.min(TAX_TABLE.length - 1, taxEffect + gameLevel)];
  }
}
