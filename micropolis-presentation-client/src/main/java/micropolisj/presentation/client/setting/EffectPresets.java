package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * The effects of the map that each {@link EffectQuality} switches on, decided here for every
 * effect, so that a new {@link EffectSwitch} falls into the presets without further code:
 *
 * <ul>
 *   <li>{@code HIGH} holds every effect that is a preset (on by default and not in {@link
 *       #NO_PRESET}), so all but the night look and the day light. They are switches of their own
 *       that no preset changes and that stay as the player set them under every quality.
 *   <li>{@code LOW} holds the effects of {@code HIGH} that keep no frame loop of their own, which
 *       {@link EffectSwitch#isAnimates} says. The exceptions are the {@link #BURSTS} and the {@link
 *       #STANDING_LOOPS}.
 *   <li>{@code OFF} holds none.
 * </ul>
 */
public final class EffectPresets {
  /**
   * The effects that {@code animates} says run a loop of their own, but only for a short burst
   * after something the player did and not while the map rests, so they cost no frame while nothing
   * is built.
   */
  private static final Set<EffectSwitch> BURSTS = Set.of(MapEffect.BUILD_FEEDBACK);

  /**
   * The effects that stay on with reduced motion and stand still then, so that {@code animates} is
   * false, but that run a loop of their own on a resting map otherwise.
   */
  private static final Set<EffectSwitch> STANDING_LOOPS = Set.of(BuildingEffect.STAGE_LIGHTS);

  /**
   * The night look and the change of the time of day change how the whole city looks, so no quality
   * preset decides on them.
   */
  private static final Set<EffectSwitch> NO_PRESET =
      Set.of(MapEffect.NIGHT_LOOK, MapEffect.DAY_LIGHT);

  /** The night look is a fixed tint of the whole city, so it is off until the player wants it. */
  private static final Set<EffectSwitch> OFF_BY_DEFAULT = Set.of(MapEffect.NIGHT_LOOK);

  private EffectPresets() {}

  /**
   * Whether the effect is on until the player switches it off: every effect in the modern mode,
   * except the night look. A new constant is on without further code.
   */
  public static boolean isOnByDefault(EffectSwitch effect) {
    return !OFF_BY_DEFAULT.contains(effect);
  }

  /** The effects that are on until the player switches them off. */
  public static Set<EffectSwitch> onByDefault() {
    return effectsWhere(EffectPresets::isOnByDefault);
  }

  /** The effects the preset switches on, without the ones that no preset decides on. */
  public static Set<EffectSwitch> effects(EffectQuality quality) {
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
  public static EffectQuality qualityOf(Set<EffectSwitch> on) {
    Set<EffectSwitch> presetEffectsOn =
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
  public static Set<EffectSwitch> applying(EffectQuality quality, Set<EffectSwitch> current) {
    Set<EffectSwitch> on = new LinkedHashSet<>(effects(quality));
    current.stream().filter(effect -> !isPreset(effect)).forEach(on::add);
    return Set.copyOf(on);
  }

  /**
   * Whether the effect may be shown under the ceiling, the highest level the game allows now: the
   * effects that are no preset always may.
   */
  public static boolean allows(EffectQuality ceiling, EffectSwitch effect) {
    return !isPreset(effect) || effects(ceiling).contains(effect);
  }

  // whether a quality preset decides on the effect: every effect that is on by default, but the
  // ones that change the look of the whole city, which stay as the player set them
  private static boolean isPreset(EffectSwitch effect) {
    return isOnByDefault(effect) && !NO_PRESET.contains(effect);
  }

  private static boolean isInLowQuality(EffectSwitch effect) {
    return isPreset(effect)
        && !STANDING_LOOPS.contains(effect)
        && (!effect.isAnimates() || BURSTS.contains(effect));
  }

  private static Set<EffectSwitch> effectsWhere(Predicate<EffectSwitch> condition) {
    return EffectSwitch.all().stream().filter(condition).collect(Collectors.toUnmodifiableSet());
  }
}
