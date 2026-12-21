package micropolisj.presentation.client.rules;

import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.client.settingspanel.EffectFilter;

/**
 * Finds the rules the dialog shows: the whole chosen group, or while the player searches the hits
 * of all groups, each under its own group.
 */
@RequiredArgsConstructor
final class RuleSections {
  private final RuleTexts texts;

  /** The sections to show for {@code filter}: the chosen group, or the groups with hits. */
  List<RuleSection> choose(RuleGroup chosen, EffectFilter filter) {
    if (!filter.isActive()) {
      return List.of(new RuleSection(chosen, chosen.getRules()));
    }
    return Stream.of(RuleGroup.values())
        .map(group -> new RuleSection(group, hits(group, filter)))
        .filter(section -> !section.rules().isEmpty())
        .toList();
  }

  private List<CityRule> hits(RuleGroup group, EffectFilter filter) {
    return group.getRules().stream()
        .filter(rule -> filter.matches(texts.title(rule), texts.hint(rule)))
        .toList();
  }
}
