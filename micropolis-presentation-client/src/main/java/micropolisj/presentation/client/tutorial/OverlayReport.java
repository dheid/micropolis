package micropolisj.presentation.client.tutorial;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.MapState;
import micropolisj.presentation.client.minimap.MiniMapModel;

/**
 * Tells the tutorial which overlay the mini map shows. It is called when the overlay changes and
 * when the tutorial moves on, so that an overlay that is on screen already counts too.
 */
@RequiredArgsConstructor
final class OverlayReport implements Runnable {
  private final Tutorial tutorial;
  private final MiniMapModel miniMap;

  @Override
  public void run() {
    action(miniMap.getState()).ifPresent(tutorial::playerDid);
  }

  private static Optional<PlayerAction> action(MapState state) {
    return switch (state) {
      case CRIME_OVERLAY -> Optional.of(PlayerAction.SHOWED_CRIME_MAP);
      case FIRE_OVERLAY -> Optional.of(PlayerAction.SHOWED_FIRE_MAP);
      case POLLUTE_OVERLAY -> Optional.of(PlayerAction.SHOWED_POLLUTION_MAP);
      case TRAFFIC_OVERLAY -> Optional.of(PlayerAction.SHOWED_TRAFFIC_MAP);
      default -> Optional.empty();
    };
  }
}
