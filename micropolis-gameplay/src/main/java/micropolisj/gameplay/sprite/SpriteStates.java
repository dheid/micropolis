package micropolisj.gameplay.sprite;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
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

  private final CityParts parts;

  @Override
  public void sync(StateCursor state) {
    Sprite[] present = parts.getSprites().toArray();
    int count = state.sync(present.length);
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
    SpriteKind kind = checkNotNull(state.sync(null, SpriteKind.class));
    Sprite sprite = checkNotNull(BLANKS.get(kind), "no sprite of kind %s", kind).apply(parts);
    syncFields(sprite, state);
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
