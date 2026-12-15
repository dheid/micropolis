package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** The recently played cities, as the settings store them. */
class RecentCityListTest {
  private static final String FIRST = "a.cty";
  private static final String SECOND = "b.cty";
  private static final String COUNT_KEY = "recent.cities.count";
  private static final String CITY_KEY_PREFIX = "recent.city.";

  private final FakePreferenceStore store = new FakePreferenceStore();
  private final RecentCityList cities = RecentCityList.read(store);

  private List<String> reloaded() {
    cities.write(store);
    return RecentCityList.read(store).paths();
  }

  @Test
  void listsTheMostRecentCityFirstWithoutDuplicates() {
    List.of(FIRST, SECOND, FIRST).forEach(cities::add);

    assertThat(reloaded()).containsExactly(FIRST, SECOND);
  }

  @Test
  void keepsAtMostTenCities() {
    IntStream.range(0, 12).forEach(i -> cities.add(i + ".cty"));

    assertThat(reloaded()).hasSize(10).startsWith("11.cty");
  }

  @Test
  void forgetsARemovedCity() {
    List.of(FIRST, SECOND).forEach(cities::add);
    cities.write(store);
    cities.remove(FIRST);

    assertThat(reloaded()).containsExactly(SECOND);
  }

  @Test
  void forgetsAllCitiesWhenCleared() {
    List.of(FIRST, SECOND).forEach(cities::add);
    cities.write(store);
    cities.clear();

    assertThat(reloaded()).isEmpty();
  }

  @Test
  void readsNoMoreThanTenCities() {
    store.storeInt(COUNT_KEY, 12);
    IntStream.range(0, 12).forEach(i -> store.store(CITY_KEY_PREFIX + i, i + ".cty"));

    assertThat(RecentCityList.read(store).paths()).hasSize(10);
  }

  @Test
  void skipsAnEmptyEntry() {
    store.storeInt(COUNT_KEY, 2);
    store.store(CITY_KEY_PREFIX + 1, SECOND);

    assertThat(RecentCityList.read(store).paths()).containsExactly(SECOND);
  }
}
