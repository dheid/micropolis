package micropolisj.presentation.client.maplook;

import java.util.List;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.event.MicropolisMessage;

/** The fireworks that celebrate a city that reaches a new class: what bursts when and where. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FireworkShow {
  /** The seed of the game, so that its fireworks look the same every time. */
  public static final long SEED = 1989;

  /** How long a burst is seen. */
  public static final int BURST_MILLIS = 1400;

  private static final int BURST_COUNT = 7;

  /** Never more than three bursts start a second, so that nothing flashes. */
  private static final int GAP_MILLIS = 450;

  // the upper part of the view, so that the city below stays visible
  private static final float LEFT = 0.15f;
  private static final float RIGHT = 0.85f;
  private static final float TOP = 0.15f;
  private static final float BOTTOM = 0.55f;

  private static final float SEED_RANGE = 100f;

  /** Gold, red, green, blue and violet, taken in turn. */
  private static final List<Integer> COLORS =
      List.of(0xFFFFD27A, 0xFFFF6B5E, 0xFF7CFF9B, 0xFF7AB8FF, 0xFFE08CFF);

  @Getter private final List<FireworkBurst> bursts;

  public static FireworkShow randomFrom(RandomGenerator random) {
    return new FireworkShow(
        IntStream.range(0, BURST_COUNT)
            .mapToObj(number ->
                new FireworkBurst(
                    number * GAP_MILLIS,
                    random.nextFloat(LEFT, RIGHT),
                    random.nextFloat(TOP, BOTTOM),
                    COLORS.get(number % COLORS.size()),
                    random.nextFloat(SEED_RANGE)))
            .toList());
  }

  /** Whether the message says that the city reached a new class. */
  public static boolean celebrates(MicropolisMessage message) {
    return switch (message) {
      case POP_2K_REACHED, POP_10K_REACHED, POP_50K_REACHED, POP_100K_REACHED, POP_500K_REACHED ->
          true;
      default -> false;
    };
  }

  public boolean isOver(int millis) {
    return millis > bursts.getLast().startMillis() + BURST_MILLIS;
  }
}
