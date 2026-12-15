package micropolisj.presentation.playtest.picture;

import java.util.List;
import java.util.Locale;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.event.MicropolisMessage;
import org.jspecify.annotations.Nullable;

/**
 * One picture to paint.
 *
 * @param view what to show
 * @param area the tiles of a {@link PictureView#MAP}; other views ignore it
 * @param tileSize the pixels per tile of a map, 16 being the original size
 * @param overlay the overlay of a {@link PictureView#MINIMAP}
 * @param mark the tile to frame on a map, or to explain in a {@link PictureView#ZONE}
 * @param messages the messages to list in {@link PictureView#MESSAGES}
 * @param locale the language and number formats of the texts
 */
public record PictureRequest(
    PictureView view,
    TileArea area,
    int tileSize,
    MapState overlay,
    @Nullable Tile mark,
    List<MicropolisMessage> messages,
    Locale locale) {

  // keeps its own list of the messages
  public PictureRequest {
    messages = List.copyOf(messages);
  }
}
