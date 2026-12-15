package micropolisj.presentation.client.setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The recently used city files, most recent first, and how they are stored. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RecentCityList {
  private static final int MAX_CITIES = 10;
  private static final String COUNT_KEY = "recent.cities.count";
  private static final String CITY_KEY_PREFIX = "recent.city.";

  private final List<String> cities = new ArrayList<>();

  public static RecentCityList read(PreferenceStore preferences) {
    RecentCityList list = new RecentCityList();
    int count = Math.min(preferences.getInt(COUNT_KEY, 0), MAX_CITIES);
    for (int i = 0; i < count; i++) {
      String path = preferences.get(CITY_KEY_PREFIX + i, "");
      if (!path.isEmpty()) {
        list.cities.add(path);
      }
    }
    return list;
  }

  public void write(PreferenceStore preferences) {
    preferences.storeInt(COUNT_KEY, cities.size());
    for (int i = 0; i < MAX_CITIES; i++) {
      if (i < cities.size()) {
        preferences.store(CITY_KEY_PREFIX + i, cities.get(i));
      } else {
        preferences.forget(CITY_KEY_PREFIX + i);
      }
    }
  }

  /** Unmodifiable. */
  public List<String> paths() {
    return Collections.unmodifiableList(cities);
  }

  public void add(String path) {
    cities.remove(path);
    cities.add(0, path);
    if (cities.size() > MAX_CITIES) {
      cities.remove(MAX_CITIES);
    }
  }

  public void remove(String path) {
    cities.remove(path);
  }

  public void clear() {
    cities.clear();
  }
}
