package micropolisj.presentation.client.setting;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The texts that name the effects of the map. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EffectTexts {
  /** The key of the text that names the switch of {@code effect}. */
  public static String textKeyOf(EffectSwitch effect) {
    return "settings.effect." + effect.getKey();
  }
}
