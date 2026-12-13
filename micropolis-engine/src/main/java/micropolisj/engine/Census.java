package micropolisj.engine;

import com.google.common.collect.EnumMultiset;
import com.google.common.collect.Multiset;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/** Counts what the map scan finds in a city. */
final class Census implements CensusView {

  /** Residents that one hospital or church serves. */
  private static final int RESIDENTS_PER_HOSPITAL_OR_CHURCH = 256;

  private final Multiset<CensusCounter> counts = EnumMultiset.create(CensusCounter.class);

  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int needHospital;

  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int needChurch;

  @Getter(AccessLevel.PACKAGE)
  private BudgetCensus budgetCensus = new BudgetCensus(0, 0, 0, 0, 0);

  @Override
  public int get(CensusCounter counter) {
    return counts.count(counter);
  }

  void count(CensusCounter counter) {
    add(counter, 1);
  }

  void add(CensusCounter counter, int amount) {
    counts.add(counter, amount);
  }

  /** Takes over a number of a city file, which is untrusted. */
  void restore(CensusCounter counter, int value) {
    counts.setCount(counter, Math.max(0, value));
  }

  /** Starts the next map scan; the needs and the budget numbers stay. */
  void clear() {
    counts.clear();
  }

  void clear(CensusCounter counter) {
    counts.setCount(counter, 0);
  }

  void assessNeeds() {
    int demand = get(CensusCounter.RESIDENTIAL_POPULATION) / RESIDENTS_PER_HOSPITAL_OR_CHURCH;
    needHospital = Integer.compare(demand, get(CensusCounter.HOSPITAL));
    needChurch = Integer.compare(demand, get(CensusCounter.CHURCH));
  }

  void rememberForBudget(int totalPop) {
    budgetCensus =
        new BudgetCensus(
            totalPop,
            get(CensusCounter.ROAD),
            get(CensusCounter.RAIL),
            get(CensusCounter.FIRE_STATION),
            get(CensusCounter.POLICE_STATION));
  }
}
