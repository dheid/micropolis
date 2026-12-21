package micropolisj.presentation.client.maplook.effect;

import java.time.Duration;

/**
 * How the colors of the map look for the state of the city: a thriving city is a little more vivid
 * and warm, a city in crisis a little paler and cooler. The look follows the city score of the
 * evaluation and changes slowly ({@link #approach}), so that the player feels the state of the city
 * before reading a number and never sees a flash.
 *
 * @param saturation how strong the colors are; 1 keeps them
 * @param warmth how far red is raised and blue lowered, as a share of their value; 0 keeps them
 */
public record CityMood(float saturation, float warmth) {
  /** The saturation of a city at score 0. */
  public static final float PALE = 0.85f;

  /** The saturation of a city at the best score. */
  public static final float VIVID = 1.12f;

  /** The warmth of a city at the best score, and the coolness (negative) at score 0. */
  public static final float WARMTH = 0.03f;

  /** The largest change of the saturation a second, so that the look never jumps. */
  public static final float CHANGE_PER_SECOND = 0.02f;

  /** The best score of the evaluation; the worst is 0. */
  public static final int BEST_SCORE = 1000;

  /** The look of a city at the middle score: the colors of the tiles as they are. */
  public static final CityMood NEUTRAL = new CityMood(1f, 0f);

  private static final int MIDDLE_SCORE = BEST_SCORE / 2;

  /** The look for a city score from 0 to 1000, linear between the middle and each end. */
  public static CityMood forScore(int score) {
    float level = Math.clamp((float) (score - MIDDLE_SCORE) / MIDDLE_SCORE, -1f, 1f);
    float end = level < 0 ? PALE : VIVID;
    float share = Math.abs(level);
    return new CityMood(1f * (1 - share) + end * share, level * WARMTH);
  }

  /**
   * The look after [elapsedMillis] on the way to [target]: the saturation moves by at most {@link
   * #CHANGE_PER_SECOND} a second, the warmth by the same share of its way, and neither passes the
   * target.
   */
  public CityMood approach(CityMood target, long elapsedMillis) {
    float step =
        CHANGE_PER_SECOND
            * Duration.ofMillis(Math.max(0, elapsedMillis)).toNanos()
            / Duration.ofSeconds(1).toNanos();
    float distance = Math.abs(target.saturation - saturation);
    if (step >= distance) {
      return target;
    }
    float share = step / distance;
    return new CityMood(
        saturation + (target.saturation - saturation) * share,
        warmth + (target.warmth - warmth) * share);
  }
}
