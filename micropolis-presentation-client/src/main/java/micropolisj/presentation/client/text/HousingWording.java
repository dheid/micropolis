package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/**
 * Which words the texts about the housing problem use. With {@link CityRule#HOUSING_FROM_DEMAND}
 * the complaint follows the demand for homes, so it is a shortage rather than a matter of costs.
 */
public final class HousingWording {
  private static final Set<String> HOUSING_KEYS =
      Set.of(
          "problem.HOUSING",
          "HOUSING_SOLVED",
          "HOUSING_SOLVED_BY_HOMES",
          "chronicle.HOUSING_SOLVED");

  private final BooleanSupplier shortage;

  private HousingWording(BooleanSupplier shortage) {
    this.shortage = checkNotNull(shortage);
  }

  /** The words for a city whose rule {@code shortage} tells each time. */
  public static HousingWording shortageIf(BooleanSupplier shortage) {
    return new HousingWording(shortage);
  }

  /** The words for the city of {@code settings}, both asked each time they are needed. */
  public static HousingWording forCity(Supplier<CitySettings> settings) {
    checkNotNull(settings);
    return shortageIf(() -> settings.get().has(CityRule.HOUSING_FROM_DEMAND));
  }

  /** The words of the classic game, which speak of costs. */
  public static HousingWording costs() {
    return shortageIf(() -> false);
  }

  /** Whether the texts speak of a shortage now. */
  public boolean isShortage() {
    return shortage.getAsBoolean();
  }

  /** The key to look up for {@code key}, which has another one while there is a shortage. */
  public String keyFor(String key) {
    return isShortage() && HOUSING_KEYS.contains(key) ? key + ".shortage" : key;
  }
}
