package micropolisj.presentation.client.score.sector;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.score.keeping.WatchedRun;

/** A city without a run, which keeps its listeners alive as a city does. */
final class FakeCityEvents implements CityEventSource {

  private final List<CityListener> listeners = new ArrayList<>();

  WatchedRun watched() {
    return new WatchedRun(
        this,
        Optional::empty,
        () -> 0,
        () -> 0L,
        Optional::empty,
        () -> "Springfield",
        state -> {
          throw new UnsupportedOperationException("no result is entered here");
        },
        () -> GameMode.MODERN);
  }

  @Override
  public void subscribe(CityListener listener) {
    listeners.add(listener);
  }

  @Override
  public void unsubscribe(CityListener listener) {
    listeners.remove(listener);
  }
}
