package micropolisj.presentation.client.minimap;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.foundation.view.CityCenter;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.SpriteView;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.view.CityEventSource;

/** A city as the year-start overlays see it: its overlays, its time and its events. */
@Getter(AccessLevel.PACKAGE)
final class YearStartCity {
  private final GridOverlay landValue = new GridOverlay();
  private final GridOverlay crime = new GridOverlay();
  private final GridOverlay pollution = new GridOverlay();
  private final List<MapListener> mapListeners = new ArrayList<>();
  private final List<CityListener> cityListeners = new ArrayList<>();
  private int cityTime;

  /** Makes the overlays follow this city. */
  void follow(YearStartOverlays overlays) {
    overlays.follow(source(), events(), () -> cityTime);
  }

  /** The city evaluates at the given time, as it does once a year and after loading. */
  void evaluateAt(int week) {
    cityTime = week;
    List.copyOf(cityListeners).forEach(CityListener::evaluationChanged);
  }

  /** The whole map is replaced, as after loading or a jump in time. */
  void replaceMapAt(int week) {
    cityTime = week;
    List.copyOf(mapListeners).forEach(MapListener::wholeMapChanged);
  }

  private CityEventSource events() {
    return new CityEventSource() {
      @Override
      public void subscribe(CityListener listener) {
        cityListeners.add(listener);
      }

      @Override
      public void unsubscribe(CityListener listener) {
        cityListeners.remove(listener);
      }
    };
  }

  MapSource source() {
    MapEventSource events =
        new MapEventSource() {
          @Override
          public void subscribe(MapListener listener) {
            mapListeners.add(listener);
          }

          @Override
          public void unsubscribe(MapListener listener) {
            mapListeners.remove(listener);
          }
        };
    GridOverlay other = new GridOverlay();
    CityCenter center =
        new CityCenter() {
          @Override
          public int getCenterX() {
            return 0;
          }

          @Override
          public int getCenterY() {
            return 0;
          }
        };
    CityOverlays overlays =
        new CityOverlays(pollution, crime, other, other, other, other, landValue, other, center);
    return new MapSource(
        new FixedTiles((char) 0, /* powered= */ false),
        overlays,
        () -> new SpriteView[0],
        events,
        () -> WindDirection.EAST);
  }
}
