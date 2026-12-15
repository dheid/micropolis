package micropolisj.presentation.client.persistence;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/** Remembers which paths were added to and removed from the recent cities. */
final class FakeRecentCities implements RecentCityRecorder {
  @Getter private final List<String> remembered = new ArrayList<>();
  @Getter private final List<String> forgotten = new ArrayList<>();

  @Override
  public void remember(String path) {
    remembered.add(path);
  }

  @Override
  public void forget(String path) {
    forgotten.add(path);
  }
}
