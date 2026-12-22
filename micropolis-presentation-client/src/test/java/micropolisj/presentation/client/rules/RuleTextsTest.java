package micropolisj.presentation.client.rules;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class RuleTextsTest {
  private static final RuleTexts ENGLISH = new RuleTexts(STRINGS::getString);

  @Test
  void keysTheTitleByTheRule() {
    assertThat(RuleTexts.titleKey(CityRule.RAIL_NOISE)).isEqualTo("rule.RAIL_NOISE");
  }

  @Test
  void keysTheHintByTheRule() {
    assertThat(RuleTexts.hintKey(CityRule.RAIL_NOISE)).isEqualTo("rule.RAIL_NOISE.hint");
  }

  @Test
  void readsTheTitleFromTheBundle() {
    assertThat(ENGLISH.title(CityRule.RAIL_NOISE)).isEqualTo("Busy Rail Lines Pollute");
  }

  @Test
  void shortensTheTitleOfThePortTrade() {
    assertThat(ENGLISH.title(CityRule.PORT_TRADE))
        .isEqualTo("Seaports Lift Industry, Airports Lift Commerce");
  }

  @Test
  void givesEveryRuleAnEnglishHint() {
    assertThat(Stream.of(CityRule.values()).map(ENGLISH::hint)).noneMatch(String::isBlank);
  }
}
