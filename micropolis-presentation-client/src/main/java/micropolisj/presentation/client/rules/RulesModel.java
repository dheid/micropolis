package micropolisj.presentation.client.rules;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.Setter;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.client.settingspanel.EffectFilter;

/**
 * The rules dialog without a window: an edited copy of the rules of a city, the group that is
 * chosen and the search over the titles and hints of all groups. Nothing leaves it before the front
 * end takes {@link #rules()} on Save, so Cancel and Escape need no undo. A front end draws {@link
 * #view()}, which it asks for again after each change.
 */
public final class RulesModel {
  private final Set<CityRule> original;
  private final Set<CityRule> edited;
  private final RuleSections sections;
  private final Locale locale;

  private RuleGroup chosen = RuleGroup.GROWTH;

  /**
   * The text of the search: the rules whose title or hint contains it are shown, in all groups,
   * below the name of their group. Blank text shows the chosen group again.
   */
  @Setter private String query = "";

  /**
   * Edits a copy of the {@code current} rules; the search reads {@code texts} in {@code locale}.
   */
  public RulesModel(Set<CityRule> current, RuleTexts texts, Locale locale) {
    this.original = EnumSet.noneOf(CityRule.class);
    this.original.addAll(current);
    this.edited = EnumSet.copyOf(this.original);
    this.sections = new RuleSections(texts);
    this.locale = locale;
  }

  /** The dialog as it is now. */
  public RulesView view() {
    EffectFilter filter = new EffectFilter(query, locale);
    return new RulesView(query, filter.isActive(), chosen, sections.choose(chosen, filter), edited);
  }

  /** Chooses the group, which clears the search. */
  public void chooseGroup(RuleGroup group) {
    chosen = group;
    query = "";
  }

  public void switchRule(CityRule rule, boolean on) {
    if (on) {
      edited.add(rule);
    } else {
      edited.remove(rule);
    }
  }

  /** Switches off the rules that are shown: those of the chosen group, or the search hits. */
  public void turnShownOff() {
    edited.removeAll(shownRules());
  }

  /** Switches on the rules that are shown: those of the chosen group, or the search hits. */
  public void turnShownOn() {
    edited.addAll(shownRules());
  }

  public void turnAllOff() {
    edited.clear();
  }

  public void turnAllOn() {
    edited.addAll(EnumSet.allOf(CityRule.class));
  }

  /** Whether the edited rules differ from those the dialog was opened with. */
  public boolean isChanged() {
    return !original.equals(edited);
  }

  /** The edited rules, which the front end takes on Save. */
  public Set<CityRule> rules() {
    return Set.copyOf(edited);
  }

  private List<CityRule> shownRules() {
    return view().sections().stream().flatMap(section -> section.rules().stream()).toList();
  }
}
