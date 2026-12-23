package micropolisj.presentation.client.setting;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import micropolisj.gameplay.setting.GameMode;

/**
 * An optional effect of the large and the small map in one of the modes, with a switch of its own
 * in the settings. The key names the stored preference and the texts of the switch ({@code
 * settings.effect.<key>}). A new effect appends one constant to {@link MapEffect} or, if it shows
 * what a building does, to {@link BuildingEffect}, one branch in {@code CityMapState.show} and its
 * texts (docs/EXTENDING.md).
 */
public sealed interface EffectSwitch permits MapEffect, BuildingEffect {
  /** The name of the constant, unique among all effects. */
  String name();

  String getKey();

  GpuUse getGpuUse();

  /** Whether the effect moves by itself. */
  boolean isAnimates();

  /** The mode whose pictures the effect is made for; the other mode never shows it. */
  default GameMode getMode() {
    return GameMode.MODERN;
  }

  /** Every effect, in the order of the settings. */
  static List<EffectSwitch> all() {
    return Stream.<EffectSwitch>concat(
            Arrays.stream(MapEffect.values()), Arrays.stream(BuildingEffect.values()))
        .toList();
  }
}
