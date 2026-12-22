package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class MapEffectTest {
  @Test
  void givesEveryEffectItsOwnKey() {
    assertThat(EffectSwitch.all().stream().map(EffectSwitch::getKey).distinct())
        .hasSize(EffectSwitch.all().size());
  }

  @Test
  void namesTheTextOfASwitchByItsKey() {
    assertThat(EffectTexts.textKeyOf(MapEffect.SMOG)).isEqualTo("settings.effect.smog");
  }

  @ParameterizedTest
  @MethodSource("micropolisj.presentation.client.setting.EffectSwitch#all")
  void hasAnEnglishTextForItsSwitch(EffectSwitch effect) {
    assertThat(GuiStrings.STRINGS.containsKey(EffectTexts.textKeyOf(effect))).isTrue();
  }
}
