package micropolisj.presentation.client.audio;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.map.CityLocation;

/**
 * The bright ding when a building rises a step ({@code zone-grown}, only in the modern set). Its
 * variants are the notes of a chord: a building that rises shortly after the last ding takes the
 * next higher one and stays on the highest, after a rest the chord begins again. A ding right after
 * another one is dropped, and so is one too many within {@link #WINDOW_MILLIS}, because a fast game
 * would otherwise turn the reward into a nuisance.
 */
public final class ZoneGrownSound implements Consumer<CityLocation> {
  private static final NamedSound ZONE_GROWN = new NamedSound("zone-grown", SoundFamily.BUILDING);
  private static final int HIGHEST_STEP = 3;

  private static final long SHORTEST_GAP_MILLIS = 150;
  private static final long CHORD_MILLIS = 2000;

  /**
   * The most dings within {@link #WINDOW_MILLIS}. A grown city seen at the normal or fast speed
   * stays below it; the fastest speed would reach more than twenty.
   */
  private static final int MOST_IN_WINDOW = 6;

  private static final long WINDOW_MILLIS = 10_000;

  private final CitySounds sounds;
  private final LongSupplier milliseconds;

  /** When the dings of the last window were heard, the latest one last. */
  private final Deque<Long> heardAt = new ArrayDeque<>();

  private int step;

  /**
   * @param milliseconds a clock that never goes backwards
   */
  public ZoneGrownSound(CitySounds sounds, LongSupplier milliseconds) {
    this.sounds = checkNotNull(sounds);
    this.milliseconds = checkNotNull(milliseconds);
  }

  /** A building at {@code place}, in view, is taller than it ever was. */
  @Override
  public void accept(CityLocation place) {
    long now = milliseconds.getAsLong();
    Long last = heardAt.peekLast();
    while (!heardAt.isEmpty() && now - heardAt.getFirst() >= WINDOW_MILLIS) {
      heardAt.removeFirst();
    }
    boolean tooSoon = last != null && now - last < SHORTEST_GAP_MILLIS;
    if (tooSoon || heardAt.size() >= MOST_IN_WINDOW) {
      return;
    }
    boolean climbs = last != null && now - last < CHORD_MILLIS;
    step = climbs ? Math.min(step + 1, HIGHEST_STEP) : 0;
    heardAt.addLast(now);
    sounds.playStep(ZONE_GROWN, step, place);
  }
}
