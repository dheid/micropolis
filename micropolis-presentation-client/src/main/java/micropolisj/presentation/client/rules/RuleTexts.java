package micropolisj.presentation.client.rules;

import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.CityRule;

/**
 * The texts of the rules: the title and the hint below it, looked up by their keys in the bundle of
 * the language of the player.
 */
@RequiredArgsConstructor
public final class RuleTexts {
  private final Function<String, String> lookup;

  /** The key of the title of the rule in the bundle. */
  public static String titleKey(CityRule rule) {
    return "rule." + rule.name();
  }

  /** The key of the hint of the rule in the bundle. */
  public static String hintKey(CityRule rule) {
    return titleKey(rule) + ".hint";
  }

  public String title(CityRule rule) {
    return lookup.apply(titleKey(rule));
  }

  public String hint(CityRule rule) {
    return lookup.apply(hintKey(rule));
  }
}
