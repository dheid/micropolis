package micropolisj.presentation.client.map;

import lombok.Setter;
import micropolisj.foundation.view.MapSource;

/**
 * Whether the looping tiles of the maps move. A map that listens through {@link #gate} hears of no
 * next image while the animation is off, so it repaints nothing; the city itself goes on as before.
 */
public final class TileAnimation {
  @Setter private boolean on = true;

  /** The source as the maps that obey this switch listen to it. */
  public MapSource gate(MapSource source) {
    return new MapSource(
        source.tiles(),
        source.overlays(),
        source.sprites(),
        new GatedMapEvents(source.events(), () -> on));
  }
}
