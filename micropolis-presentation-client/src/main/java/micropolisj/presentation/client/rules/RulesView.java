package micropolisj.presentation.client.rules;

import java.util.List;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;

/**
 * What the rules dialog shows at one moment: the text of the search, the group that is chosen (none
 * looks chosen while the player {@code searching}), the sections with the rules to show, and the
 * rules that are on. A new view is made after every change, so that a front end compares them.
 */
public record RulesView(
    String query,
    boolean searching,
    RuleGroup chosenGroup,
    List<RuleSection> sections,
    Set<CityRule> on) {

  public RulesView {
    sections = List.copyOf(sections);
    on = Set.copyOf(on);
  }

  /** The number of rules the sections show. */
  public int shownCount() {
    return sections.stream().mapToInt(section -> section.rules().size()).sum();
  }
}
