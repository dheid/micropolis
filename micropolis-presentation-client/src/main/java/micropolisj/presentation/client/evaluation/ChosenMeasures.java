package micropolisj.presentation.client.evaluation;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import micropolisj.presentation.client.setting.PreferenceStore;

/**
 * The measures by which the player judges their cities: at most three, in the order chosen, the
 * same for all cities. Each change is stored at once.
 */
public final class ChosenMeasures {
  private static final String KEY = "chosen_measures";
  private static final int MAXIMUM = 3;

  private final PreferenceStore preferences;
  private final List<CityMeasure> chosen;
  private final List<Runnable> listeners = new ArrayList<>();

  public ChosenMeasures(PreferenceStore preferences) {
    this.preferences = preferences;
    this.chosen = new ArrayList<>(stored(preferences));
  }

  private static List<CityMeasure> stored(PreferenceStore preferences) {
    return Splitter.on(',')
        .splitToStream(preferences.get(KEY, ""))
        .flatMap(name ->
            Arrays.stream(CityMeasure.values()).filter(measure -> measure.name().equals(name)))
        .distinct()
        .limit(MAXIMUM)
        .toList();
  }

  /** Unmodifiable. */
  public List<CityMeasure> get() {
    return List.copyOf(chosen);
  }

  /**
   * Chooses a measure, if fewer than three are chosen.
   *
   * @return whether the measure is chosen now
   */
  public boolean choose(CityMeasure measure) {
    if (chosen.contains(measure)) {
      return true;
    }
    if (chosen.size() == MAXIMUM) {
      return false;
    }
    chosen.add(measure);
    changed();
    return true;
  }

  public void remove(CityMeasure measure) {
    if (chosen.remove(measure)) {
      changed();
    }
  }

  /** Where a city stands in each chosen measure. */
  public List<MeasureStanding> standings(YearlyValues values) {
    return chosen.stream().map(values::standing).toList();
  }

  /** Has {@code listener} called after each change of the choice; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void changed() {
    preferences.store(KEY, Joiner.on(',').join(chosen));
    preferences.flush();
    List.copyOf(listeners).forEach(Runnable::run);
  }
}
