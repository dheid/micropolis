package micropolisj.presentation.client.tutorial;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.experimental.Accessors;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.tool.MicropolisTool;

/** Reads the city of a running lesson and remembers what the player did meanwhile. */
@Accessors(fluent = true)
final class LiveReadings implements LessonReadings {
  private final LessonCity city;
  @Getter private final TileView tiles;
  @Getter private final CityOverlays overlays;
  @Getter private final LessonAccounts accounts;
  private final Set<PlayerAction> done = EnumSet.noneOf(PlayerAction.class);

  LiveReadings(LessonCity city) {
    this.city = city;
    tiles = city.tiles();
    overlays = city.overlays();
    accounts = city.accounts();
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
  public int costOf(MicropolisTool tool) {
    return tool.costIn(city.options().get().tuningInForce());
  }

  @Override
  public int cityTime() {
    return city.cityTime().getAsInt();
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
