package micropolisj.presentation.client.game;

import java.util.Set;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.persistence.UnsavedChanges;

/** The changes the player makes to the mode of the running city and to its rules. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class ModeActions {
  private final Supplier<CitySettings> choices;
  private final UnsavedChanges changes;

  /** Shows the city in another mode; choosing the one it has keeps its switched rules. */
  public void chooseMode(GameMode mode) {
    if (choices.get().getOptions().mode() == mode) {
      return;
    }
    changes.playerActed();
    choices.get().setMode(mode);
  }

  /**
   * Takes over the rules the player chose in the rules dialog, and tells that the city needs saving
   * if they differ from those it has.
   */
  public void applyRules(Set<CityRule> rules) {
    CitySettings settings = choices.get();
    Set<CityRule> current = settings.getOptions().rules();
    if (current.equals(rules)) {
      return;
    }
    changes.playerActed();
    for (CityRule rule : CityRule.values()) {
      boolean on = rules.contains(rule);
      if (current.contains(rule) != on) {
        settings.switchRule(rule, on);
      }
    }
  }
}
