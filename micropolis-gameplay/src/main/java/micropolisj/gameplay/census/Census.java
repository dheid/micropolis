package micropolisj.gameplay.census;

import com.google.common.collect.EnumMultiset;
import com.google.common.collect.Multiset;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;

/** Counts what the map scan finds in a city. */
public final class Census implements CensusView {

  /** Residents that one hospital or church serves. */
  private static final int RESIDENTS_PER_HOSPITAL_OR_CHURCH = 256;

  /** The lowest need: two or more buildings too many. */
  private static final int MOST_TOO_MANY = -2;

  /** The highest need: one or more buildings missing. */
  private static final int MOST_MISSING = 1;

  private final Multiset<CensusCounter> counts = EnumMultiset.create(CensusCounter.class);

  @Getter @Setter private int needHospital;

  @Getter @Setter private int needChurch;

  /** Set by the weekly collection and by loading a city. */
  @Getter @Setter private BudgetCensus budgetCensus = new BudgetCensus(0, 0, 0, 0, 0);

  /** Counts how the trips of the zones end, a year at a time; a map scan does not clear it. */
  @Getter private final TripCensus trips = new TripCensus();

  @Override
  public int get(CensusCounter counter) {
    return counts.count(counter);
  }

  public void count(CensusCounter counter) {
    add(counter, 1);
  }

  public void add(CensusCounter counter, int amount) {
    counts.add(counter, amount);
  }

  /** Takes over a number of a city file, which is untrusted. */
  public void restore(CensusCounter counter, int value) {
    counts.setCount(counter, Math.max(0, value));
  }

  /** Starts the next map scan; the needs and the budget numbers stay. */
  public void clear() {
    counts.clear();
  }

  public void clear(CensusCounter counter) {
    counts.setCount(counter, 0);
  }

  /**
   * Tells how many hospitals and churches are missing or too many: -2 for two or more too many, -1
   * for one too many, 0 for just right and 1 for one or more missing (#1413).
   */
  public void assessNeeds() {
    int demand = get(CensusCounter.RESIDENTIAL_POPULATION) / RESIDENTS_PER_HOSPITAL_OR_CHURCH;
    needHospital = needOf(demand, get(CensusCounter.HOSPITAL));
    needChurch = needOf(demand, get(CensusCounter.CHURCH));
  }

  private static int needOf(int demand, int count) {
    return Math.clamp(demand - count, MOST_TOO_MANY, MOST_MISSING);
  }

  public void rememberForBudget(int totalPop) {
    budgetCensus =
        new BudgetCensus(
            totalPop,
            get(CensusCounter.ROAD),
            get(CensusCounter.RAIL),
            get(CensusCounter.FIRE_STATION),
            get(CensusCounter.POLICE_STATION));
  }
}
