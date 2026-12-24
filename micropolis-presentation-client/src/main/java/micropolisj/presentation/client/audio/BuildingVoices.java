package micropolisj.presentation.client.audio;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.LongSupplier;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import org.jspecify.annotations.Nullable;

/**
 * What a queried building answers with, only in the modern set: a short sound of what happens
 * inside and, about one time in {@link #JOKE_ODDS}, a joke. The same joke is not told twice in a
 * row. Queries in quick succession, as while dragging over the map, do not pile up.
 */
public final class BuildingVoices {
  private static final int JOKE_ODDS = 20;
  private static final long SHORTEST_GAP_MILLIS = 600;

  private final CitySounds sounds;
  private final RandomGenerator random;
  private final LongSupplier milliseconds;

  private @Nullable NamedSound lastJoke;
  private long answeredAt = -SHORTEST_GAP_MILLIS;

  /**
   * @param random of the front end, so that sounds never change what the simulation does
   * @param milliseconds a clock that never goes backwards
   */
  public BuildingVoices(CitySounds sounds, RandomGenerator random, LongSupplier milliseconds) {
    this.sounds = checkNotNull(sounds);
    this.random = checkNotNull(random);
    this.milliseconds = checkNotNull(milliseconds);
  }

  /** The player has asked what is on {@code tile} at {@code place}, maybe with a bird over it. */
  public void queried(int tile, CityLocation place, boolean isBirdThere) {
    long now = milliseconds.getAsLong();
    if (now - answeredAt < SHORTEST_GAP_MILLIS) {
      return;
    }
    answeredAt = now;
    BuildingVoice voice =
        isBirdThere ? BuildingVoice.BIRD : BuildingVoice.onTile(tile & TileConstants.NUMBER_MASK);
    NamedSound joke = voice.joke();
    if (joke != null && isJokeDue(joke)) {
      lastJoke = joke;
      sounds.play(joke, place);
    } else {
      sounds.play(voice.answer(), place);
    }
  }

  private boolean isJokeDue(NamedSound joke) {
    return !joke.equals(lastJoke) && sounds.isAvailable(joke) && random.nextInt(JOKE_ODDS) == 0;
  }
}
