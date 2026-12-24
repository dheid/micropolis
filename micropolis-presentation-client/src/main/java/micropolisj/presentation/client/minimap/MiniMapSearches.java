package micropolisj.presentation.client.minimap;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.district.Districts;

/** What the maps of the small map search in the whole city, each while it is shown. */
public final class MiniMapSearches {
  // one instance, so that choosing the map again searches nothing anew
  private final Function<TileView, List<MiniMapShade>> districtSearch = MiniMapSearches::shades;

  /** The sections of the map of the districts. */
  @Getter private final ShownSearch<MiniMapShade> districts = new ShownSearch<>();

  /** The places of the weak points of the network that the shown map marks. */
  @Getter private final ShownSearch<CityLocation> weakPoints = new ShownSearch<>();

  /** Tells whether rails count as roads, which the weak roads of the traffic map depend on. */
  private BooleanSupplier railsCountAsRoads = () -> false;

  /** Sets the time of the city in weeks, which tells the months apart. */
  public void setCityTime(IntSupplier cityTime) {
    districts.setCityTime(cityTime);
    weakPoints.setCityTime(cityTime);
  }

  void setListener(Runnable listener) {
    districts.setListener(listener);
    weakPoints.setListener(listener);
  }

  /**
   * Sets the rule that counts rails as roads, read at each search. The city that is already shown
   * is searched again, because its marks followed the rule of the city before.
   */
  public void setRailsCountAsRoads(BooleanSupplier rule) {
    railsCountAsRoads = checkNotNull(rule);
    weakPoints.refresh();
  }

  /** Searches what the map state of the mode shows of the city. */
  void follow(MapSource city, MapState state, GameMode mode) {
    checkNotNull(mode);
    districts.show(city, state == MapState.DISTRICT_OVERLAY ? districtSearch : null);
    weakPoints.show(
        city,
        WeakPointMap.forMap(state, mode, this::isRailRoad).map(WeakPointMap::marks).orElse(null));
  }

  /** Asks the rule of the city shown now, so that a search keeps no city before alive. */
  private boolean isRailRoad() {
    return railsCountAsRoads.getAsBoolean();
  }

  private static List<MiniMapShade> shades(TileView map) {
    return DistrictShades.shadesOf(Districts.divide(map));
  }
}
