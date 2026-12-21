package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MapEffectTest {
  @Test
  void givesEveryEffectItsOwnKey() {
    assertThat(Arrays.stream(MapEffect.values()).map(MapEffect::getKey).distinct())
        .hasSize(MapEffect.values().length);
  }

  @Test
  void namesTheTextOfASwitchByItsKey() {
    assertThat(MapEffect.SMOG.textKey()).isEqualTo("settings.effect.smog");
  }

  @ParameterizedTest
  @EnumSource(MapEffect.class)
  void hasAnEnglishTextForItsSwitch(MapEffect effect) {
    assertThat(GuiStrings.STRINGS.containsKey(effect.textKey())).isTrue();
  }
}
