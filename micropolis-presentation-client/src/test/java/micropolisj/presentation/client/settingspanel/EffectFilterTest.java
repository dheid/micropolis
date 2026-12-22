package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.setting.EffectTexts;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EffectFilterTest {
  private static EffectFilter filterFor(String query) {
    return new EffectFilter(query, Locale.ENGLISH);
  }

  @Test
  @DisplayName("an empty query is not active")
  void emptyQueryIsInactive() {
    assertThat(filterFor("").isActive()).isFalse();
  }

  @Test
  @DisplayName("a query of spaces is not active")
  void blankQueryIsInactive() {
    assertThat(filterFor("  ").isActive()).isFalse();
  }

  @Test
  @DisplayName("a query with text is active")
  void queryWithTextIsActive() {
    assertThat(filterFor("smog").isActive()).isTrue();
  }

  @Test
  @DisplayName("an empty query matches every text")
  void emptyQueryMatchesEverything() {
    assertThat(filterFor("").matches("Night Look")).isTrue();
  }

  @Test
  @DisplayName("a part of a text matches, whatever its case")
  void matchesPartOfTextIgnoringCase() {
    assertThat(filterFor("SHIPS").matches("Shadows of Ships and Aircraft")).isTrue();
  }

  @Test
  @DisplayName("spaces around the query do not matter")
  void ignoresSpacesAroundTheQuery() {
    assertThat(filterFor("  glow ").matches("Glow of Bright Lights")).isTrue();
  }

  @Test
  @DisplayName("a row matches when only its hint contains the query")
  void matchesTheHint() {
    assertThat(filterFor("graphics card").matches("Glow", "Needs a Graphics Card")).isTrue();
  }

  @Test
  @DisplayName("a text without the query does not match")
  void doesNotMatchOtherTexts() {
    assertThat(filterFor("smog").matches("Night Look", "Drawn More Simply Here")).isFalse();
  }

  @Test
  @DisplayName("the rows keep their order and only those that match stay")
  void keepsTheMatchingEffectsInOrder() {
    assertThat(
            filterFor("shadow")
                .apply(
                    List.of(MapEffect.NIGHT_LOOK, MapEffect.SPRITE_SHADOWS, MapEffect.SMOG),
                    effect ->
                        List.of(EffectTexts.textKeyOf(effect).replace("settings.effect.", ""))))
        .containsExactly(MapEffect.SPRITE_SHADOWS);
  }
}
