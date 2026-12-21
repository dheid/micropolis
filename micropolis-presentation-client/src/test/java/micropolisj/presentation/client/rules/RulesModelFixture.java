package micropolisj.presentation.client.rules;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;

/** Builds the model of the rules dialog with the English texts. */
final class RulesModelFixture {
  private static final RuleTexts ENGLISH = new RuleTexts(STRINGS::getString);

  private RulesModelFixture() {}

  static RulesModel withRules(Set<CityRule> current) {
    return new RulesModel(current, ENGLISH, Locale.ENGLISH);
  }

  static RulesModel withAllRulesOn() {
    return withRules(EnumSet.allOf(CityRule.class));
  }

  static RulesModel withAllRulesOff() {
    return withRules(EnumSet.noneOf(CityRule.class));
  }
}
