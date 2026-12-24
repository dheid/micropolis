package micropolisj.presentation.client.audio;

import java.util.Arrays;
import java.util.function.IntSupplier;
import java.util.stream.IntStream;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.maplook.motion.FireLight;

/**
 * Reads from a city whether a disaster goes on. A meltdown and an earthquake are over in a moment,
 * so they last as long as anything burns, like a fire.
 *
 * @param floodTurns how many turns the flood still lasts
 */
public record CityDanger(MapSource map, IntSupplier floodTurns) implements Danger {

  @Override
  public boolean lasts(Disaster disaster) {
    return switch (disaster) {
      case FIRE, MELTDOWN, EARTHQUAKE -> isBurning();
      case FLOOD -> floodTurns.getAsInt() > 0;
      case TORNADO -> isOnTheMap(SpriteKind.TOR);
      case MONSTER -> isOnTheMap(SpriteKind.GOD);
      case AIR_CRASH -> false;
    };
  }

  private boolean isBurning() {
    TileView tiles = map.tiles();
    return IntStream.range(0, tiles.getHeight())
        .anyMatch(y ->
            IntStream.range(0, tiles.getWidth())
                .anyMatch(x -> FireLight.isFire(tiles.getTile(x, y))));
  }

  private boolean isOnTheMap(SpriteKind kind) {
    return Arrays.stream(map.sprites().get())
        .anyMatch(sprite -> sprite.getKind() == kind && sprite.isVisible());
  }
}
