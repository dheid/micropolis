package micropolisj.presentation.client.rules;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;

/** The rules of one group that the dialog shows now: all of the group, or only its search hits. */
public record RuleSection(RuleGroup group, List<CityRule> rules) {

  public RuleSection {
    rules = List.copyOf(rules);
  }
}
