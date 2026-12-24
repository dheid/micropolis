package micropolisj.presentation.client.minimap;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.ZoneFilter;
import micropolisj.gameplay.setting.GameMode;

/**
 * The small map: the city it shows, the map state chosen, and the frame of the main map that a
 * front end moves by clicking, dragging or keys. A front end listens to it and draws.
 */
public final class MiniMapModel {
  /** One pixel of the small map, as the city center was marked there. */
  private static final double MAP_PIXEL = 1.0 / MiniMapScene.TILE_SIZE;

  /** The main map, which the small map frames and moves. */
  @Getter private final MiniMapViewport viewport;

  /** The overlays of the start of the year, for maps that show what rose and fell. */
  @Getter private final YearStartOverlays yearStart = new YearStartOverlays();

  /** What the shown map searches in the whole city, such as the districts. */
  @Getter private final MiniMapSearches searches = new MiniMapSearches();

  private final List<Runnable> listeners = new ArrayList<>();
  private final MapListener recentering = new WholeMapListener(this::centerOnCityCenter);
  @Getter private MapSource city;
  @Getter private MapState state = MapState.ALL;

  /** Which maps there are: the classic mode has fewer. */
  @Getter private GameMode mode = GameMode.CLASSIC;

  /** What the zone filter map lets through; it is not saved. */
  @Getter private ZoneFilter filter = ZoneFilter.open();

  /** Whether vehicles and moving disasters are marked. */
  @Getter private boolean showingVehicles;

  public MiniMapModel(MapSource city, MiniMapViewport viewport) {
    this.city = checkNotNull(city);
    this.viewport = checkNotNull(viewport);
    city.events().subscribe(recentering);
    yearStart.setListener(this::changed);
    searches.setListener(this::changed);
    viewport.subscribe(this::changed);
    centerOnCityCenter();
  }

  /** Offers the maps of the mode from now on; a map that it lacks gives way to another. */
  public void setMode(GameMode newMode) {
    checkNotNull(newMode);
    if (mode != newMode) {
      mode = newMode;
      state = MapGroup.offeredIn(state, newMode);
      searches.follow(city, state, mode);
      changed();
    }
  }

  /** Shows another city and moves the view to its center. */
  public void showCity(MapSource newCity) {
    checkNotNull(newCity);
    city.events().unsubscribe(recentering);
    city = newCity;
    city.events().subscribe(recentering);
    searches.follow(city, state, mode);
    centerOnCityCenter();
    changed();
  }

  public void select(MapState newState) {
    MapState offered = MapGroup.offeredIn(checkNotNull(newState), mode);
    if (state != offered) {
      state = offered;
      searches.follow(city, state, mode);
      changed();
    }
  }

  /** Shows on the zone filter map what the new filter lets through. */
  public void setFilter(ZoneFilter newFilter) {
    checkNotNull(newFilter);
    if (!filter.equals(newFilter)) {
      filter = newFilter;
      changed();
    }
  }

  /** Moves the main map so that the place, in tiles of the small map, is in its middle. */
  public void centerOn(double tileX, double tileY) {
    viewport.centerOn(tileX, tileY);
  }

  /** Moves the main map by a step or a screen in a direction, as the keys of the map do. */
  public void pan(int directionX, int directionY, boolean wholeScreen) {
    viewport.pan(directionX, directionY, wholeScreen);
  }

  /** Marks vehicles and moving disasters, or not. */
  public void showVehicles(boolean shown) {
    if (showingVehicles != shown) {
      showingVehicles = shown;
      changed();
    }
  }

  /** Calls the listener whenever the state, the city or the frame changes; the result stops it. */
  public Runnable subscribe(Runnable listener) {
    checkNotNull(listener);
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void centerOnCityCenter() {
    viewport.showPlace(
        city.overlays().center().getCenterX() + MAP_PIXEL,
        city.overlays().center().getCenterY() + MAP_PIXEL);
  }

  private void changed() {
    for (Runnable listener : List.copyOf(listeners)) {
      listener.run();
    }
  }
}
