package micropolisj.gameplay.census;

/** The new value of a demand valve after one update, as {@link ValveMovement} computes it. */
@FunctionalInterface
interface ValveStep {

  int apply(int valve, double ratio, int taxBonus);
}
