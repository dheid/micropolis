package micropolisj.presentation.client.tutorial;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.CityOverlays;

/** Reads the city of a running lesson and remembers what the player did meanwhile. */
@RequiredArgsConstructor
final class LiveReadings implements LessonReadings {
  private final LessonCity city;
  private final Set<PlayerAction> done = EnumSet.noneOf(PlayerAction.class);

  @Override
  public TileView tiles() {
    return city.tiles();
  }

  @Override
  public List<CityLocation> zonesWithoutRoad() {
    return city.zones().zonesWithoutRoad();
  }

  @Override
  public int population() {
    return city.population().getAsInt();
  }

  @Override
  public int funds() {
    return city.funds().getAsInt();
  }

  @Override
  public int cityTime() {
    return city.cityTime().getAsInt();
  }

  @Override
  public CityOverlays overlays() {
    return city.overlays();
  }

  @Override
  public LessonAccounts accounts() {
    return city.accounts();
  }

  @Override
  public boolean hasDone(PlayerAction action) {
    return done.contains(action);
  }

  void remember(PlayerAction action) {
    done.add(action);
  }

  void forgetActions() {
    done.clear();
  }
}
