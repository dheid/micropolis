package micropolisj.gameplay.sprite;

import static com.google.common.base.Preconditions.checkState;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The sprites on the map as a checkpoint keeps them. */
@RequiredArgsConstructor
public final class SpriteStates implements Checkpointed {

  /** A sprite of each kind, whose every value the checkpoint then replaces. */
  private static final Map<SpriteKind, Function<CityParts, Sprite>> BLANKS =
      ImmutableMap.of(
          SpriteKind.TRA, parts -> new TrainSprite(parts, 0, 0),
          SpriteKind.COP, parts -> new HelicopterSprite(parts, 0, 0),
          SpriteKind.AIR, parts -> new AirplaneSprite(parts, 0, 0),
          SpriteKind.SHI, parts -> new ShipSprite(parts, 0, 0, 1),
          SpriteKind.GOD, parts -> new MonsterSprite(parts, 0, 0),
          SpriteKind.TOR, parts -> new TornadoSprite(parts, 0, 0),
          SpriteKind.EXP, parts -> new ExplosionSprite(parts, 0, 0));

  /** The eight headings are numbered from 1; 0 is none. */
  private static final int MAX_DIRECTION = 8;

  private final CityParts parts;

  @Override
  public void sync(StateCursor state) {
    Sprite[] present = parts.getSprites().toArray();
    int count = state.syncCount(present.length);
    if (state.isReading()) {
      parts.getSprites().clear();
      IntStream.range(0, count).forEach(i -> parts.getSprites().add(read(state)));
    } else {
      for (Sprite sprite : present) {
        state.sync(sprite.getKind(), SpriteKind.class);
        syncFields(sprite, state);
      }
    }
  }

  private Sprite read(StateCursor state) {
    SpriteKind kind = state.sync(null, SpriteKind.class);
    Sprite sprite =
        Optional.ofNullable(kind)
            .map(BLANKS::get)
            .orElseThrow(() -> new IllegalStateException("no sprite of kind " + kind))
            .apply(parts);
    syncFields(sprite, state);
    checkState(
        sprite.getFrame() >= 0 && sprite.getFrame() <= sprite.getKind().getNumFrames(),
        "no frame %s",
        sprite.getFrame());
    checkState(sprite.getDir() >= 0 && sprite.getDir() <= MAX_DIRECTION, "no direction");
    return sprite;
  }

  /** What every sprite holds, then what its kind holds besides. */
  private static void syncFields(Sprite sprite, StateCursor state) {
    sprite.setOffx(state.sync(sprite.getOffx()));
    sprite.setOffy(state.sync(sprite.getOffy()));
    sprite.setWidth(state.sync(sprite.getWidth()));
    sprite.setHeight(state.sync(sprite.getHeight()));
    sprite.setFrame(state.sync(sprite.getFrame()));
    sprite.setX(state.sync(sprite.getX()));
    sprite.setY(state.sync(sprite.getY()));
    sprite.setLastX(state.sync(sprite.getLastX()));
    sprite.setLastY(state.sync(sprite.getLastY()));
    sprite.setDir(state.sync(sprite.getDir()));
    if (sprite instanceof Checkpointed kind) {
      kind.sync(state);
    }
  }
}
