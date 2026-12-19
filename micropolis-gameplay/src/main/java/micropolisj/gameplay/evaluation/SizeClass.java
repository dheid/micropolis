package micropolisj.gameplay.evaluation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The classification of a city by its size, from 0 (village) to 5 (megalopolis). */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SizeClass {

  /** Population above which a village becomes a town, city, capital, metropolis, megalopolis. */
  private static final int[] CLASS_LIMITS = {2000, 10_000, 50_000, 100_000, 500_000};

  /** The class of a city with this population. */
  public static int forPopulation(int population) {
    int reached = 0;
    while (reached < CLASS_LIMITS.length && population > CLASS_LIMITS[reached]) {
      reached++;
    }
    return reached;
  }
}
