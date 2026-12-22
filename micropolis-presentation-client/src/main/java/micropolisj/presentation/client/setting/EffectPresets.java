package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * The effects of the map that each {@link EffectQuality} switches on, decided here for every
 * effect, so that a new {@link MapEffect} falls into the presets without further code:
 *
 * <ul>
 *   <li>{@code HIGH} holds every effect that is a preset (on by default and not in {@link
 *       #NO_PRESET}), so all but the night look and the day light. They are switches of their own
 *       that no preset changes and that stay as the player set them under every quality.
 *   <li>{@code LOW} holds the effects of {@code HIGH} that keep no frame loop of their own, which
 *       {@link MapEffect#isAnimates} says. The exceptions are the {@link #BURSTS}.
 *   <li>{@code OFF} holds none.
 * </ul>
 */
public final class EffectPresets {
  /**
   * The effects that {@code animates} says run a loop of their own, but only for a short burst
   * after something the player did and not while the map rests, so they cost no frame while nothing
   * is built.
   */
  private static final Set<MapEffect> BURSTS = EnumSet.of(MapEffect.BUILD_FEEDBACK);

  /**
   * The night look and the change of the time of day change how the whole city looks, so no quality
   * preset decides on them.
   */
  private static final Set<MapEffect> NO_PRESET =
      EnumSet.of(MapEffect.NIGHT_LOOK, MapEffect.DAY_LIGHT);

  /** The night look is a fixed tint of the whole city, so it is off until the player wants it. */
  private static final Set<MapEffect> OFF_BY_DEFAULT = EnumSet.of(MapEffect.NIGHT_LOOK);

  private EffectPresets() {}

  /**
   * Whether the effect is on until the player switches it off: every effect in the modern mode,
   * except the night look. A new constant is on without further code.
   */
  public static boolean isOnByDefault(MapEffect effect) {
    return !OFF_BY_DEFAULT.contains(effect);
  }

  /** The effects that are on until the player switches them off. */
  public static Set<MapEffect> onByDefault() {
    return effectsWhere(EffectPresets::isOnByDefault);
  }

  /** The effects the preset switches on, without the ones that no preset decides on. */
  public static Set<MapEffect> effects(EffectQuality quality) {
    checkArgument(quality != EffectQuality.CUSTOM, "A custom choice has no preset");
    return switch (quality) {
      case OFF, CUSTOM -> Set.of();
      case LOW -> effectsWhere(EffectPresets::isInLowQuality);
      case HIGH -> effectsWhere(EffectPresets::isPreset);
    };
  }

  /**
   * The quality whose preset the preset effects among {@code on} are, or {@code CUSTOM} if they
   * match none; the effects that are no preset do not count.
   */
  public static EffectQuality qualityOf(Set<MapEffect> on) {
    Set<MapEffect> presetEffectsOn =
        on.stream().filter(EffectPresets::isPreset).collect(Collectors.toUnmodifiableSet());
    return Arrays.stream(EffectQuality.values())
        .filter(quality -> quality != EffectQuality.CUSTOM)
        .filter(quality -> effects(quality).equals(presetEffectsOn))
        .findFirst()
        .orElse(EffectQuality.CUSTOM);
  }

  /**
   * The effects that are on after choosing the preset: its effects and, as before, the ones that no
   * preset decides on among {@code current}.
   */
  public static Set<MapEffect> applying(EffectQuality quality, Set<MapEffect> current) {
    Set<MapEffect> on = EnumSet.noneOf(MapEffect.class);
    on.addAll(effects(quality));
    current.stream().filter(effect -> !isPreset(effect)).forEach(on::add);
    return Set.copyOf(on);
  }

  /**
   * Whether the effect may be shown under the ceiling, the highest level the game allows now: the
   * effects that are no preset always may.
   */
  public static boolean allows(EffectQuality ceiling, MapEffect effect) {
    return !isPreset(effect) || effects(ceiling).contains(effect);
  }

  // whether a quality preset decides on the effect: every effect that is on by default, but the
  // ones that change the look of the whole city, which stay as the player set them
  private static boolean isPreset(MapEffect effect) {
    return isOnByDefault(effect) && !NO_PRESET.contains(effect);
  }

  private static boolean isInLowQuality(MapEffect effect) {
    return isPreset(effect) && (!effect.isAnimates() || BURSTS.contains(effect));
  }

  private static Set<MapEffect> effectsWhere(Predicate<MapEffect> condition) {
    return Arrays.stream(MapEffect.values())
        .filter(condition)
        .collect(Collectors.toUnmodifiableSet());
  }
}
