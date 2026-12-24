package micropolisj.presentation.client.notification;

import static java.util.Map.entry;
import static micropolisj.gameplay.event.MicropolisMessage.BROWNOUTS_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.CRIME_RISING;
import static micropolisj.gameplay.event.MicropolisMessage.FIRE_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.HEAVY_TRAFFIC_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.HIGH_CRIME;
import static micropolisj.gameplay.event.MicropolisMessage.HIGH_POLLUTION;
import static micropolisj.gameplay.event.MicropolisMessage.HIGH_TRAFFIC;
import static micropolisj.gameplay.event.MicropolisMessage.LAND_VALUE_DECLINING;
import static micropolisj.gameplay.event.MicropolisMessage.POLLUTION_RISING;
import static micropolisj.gameplay.event.MicropolisMessage.POPULATION_DROP_CRIME;
import static micropolisj.gameplay.event.MicropolisMessage.POPULATION_DROP_POLLUTION;
import static micropolisj.gameplay.event.MicropolisMessage.POPULATION_DROP_TRAFFIC;
import static micropolisj.gameplay.event.MicropolisMessage.ZONES_LOST_POWER;

import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.minimap.MiniMapModel;
import org.jspecify.annotations.Nullable;

/** Takes the player to what a message is about: its place, and the overlay that explains it. */
@RequiredArgsConstructor
public final class PlaceShower {
  private static final Map<MicropolisMessage, MapState> OVERLAYS =
      Map.ofEntries(
          entry(HIGH_POLLUTION, MapState.POLLUTE_OVERLAY),
          entry(POLLUTION_RISING, MapState.POLLUTE_OVERLAY),
          entry(POPULATION_DROP_POLLUTION, MapState.POLLUTE_OVERLAY),
          entry(LAND_VALUE_DECLINING, MapState.LANDVALUE_OVERLAY),
          entry(HIGH_CRIME, MapState.CRIME_OVERLAY),
          entry(CRIME_RISING, MapState.CRIME_OVERLAY),
          entry(POPULATION_DROP_CRIME, MapState.CRIME_OVERLAY),
          entry(HIGH_TRAFFIC, MapState.TRAFFIC_OVERLAY),
          entry(HEAVY_TRAFFIC_REPORT, MapState.TRAFFIC_OVERLAY),
          entry(POPULATION_DROP_TRAFFIC, MapState.TRAFFIC_OVERLAY),
          entry(FIRE_REPORT, MapState.FIRE_OVERLAY),
          entry(ZONES_LOST_POWER, MapState.POWER_OVERLAY),
          entry(BROWNOUTS_REPORT, MapState.POWER_OVERLAY));

  private final MiniMapModel miniMap;

  /** Whether there is anything to show for a message that happened at {@code place}, if any. */
  public static boolean canShow(@Nullable MicropolisMessage message, @Nullable CityLocation place) {
    return place != null || (message != null && overlayOf(message).isPresent());
  }

  /** The small map that explains a message, for the messages that have one. */
  static Optional<MapState> overlayOf(MicropolisMessage message) {
    return Optional.ofNullable(OVERLAYS.get(message));
  }

  /** Centers the map on {@code place} and switches the small map to what explains the message. */
  public void show(@Nullable MicropolisMessage message, @Nullable CityLocation place) {
    if (place != null) {
      miniMap.getViewport().showPlace(place.getX(), place.getY());
    }
    if (message != null) {
      overlayOf(message).ifPresent(miniMap::select);
    }
  }
}
