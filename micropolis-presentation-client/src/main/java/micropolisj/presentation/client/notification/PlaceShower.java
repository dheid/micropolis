package micropolisj.presentation.client.notification;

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
  private final MiniMapModel miniMap;

  /** Whether there is anything to show for a message that happened at {@code place}, if any. */
  public static boolean canShow(@Nullable MicropolisMessage message, @Nullable CityLocation place) {
    return place != null || (message != null && overlayOf(message).isPresent());
  }

  /** The small map that explains a message, for the messages that have one. */
  static Optional<MapState> overlayOf(MicropolisMessage message) {
    return switch (message) {
      case HIGH_POLLUTION, POPULATION_DROP_POLLUTION -> Optional.of(MapState.POLLUTE_OVERLAY);
      case HIGH_CRIME, POPULATION_DROP_CRIME -> Optional.of(MapState.CRIME_OVERLAY);
      case HIGH_TRAFFIC, HEAVY_TRAFFIC_REPORT, POPULATION_DROP_TRAFFIC ->
          Optional.of(MapState.TRAFFIC_OVERLAY);
      case FIRE_REPORT -> Optional.of(MapState.FIRE_OVERLAY);
      default -> Optional.empty();
    };
  }

  /** Centers the map on {@code place} and switches the small map to what explains the message. */
  public void show(@Nullable MicropolisMessage message, @Nullable CityLocation place) {
    if (place != null) {
      miniMap.centerOn(place.getX(), place.getY());
    }
    if (message != null) {
      overlayOf(message).ifPresent(miniMap::select);
    }
  }
}
