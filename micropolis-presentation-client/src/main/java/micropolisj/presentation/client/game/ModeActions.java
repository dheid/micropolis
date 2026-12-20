package micropolisj.presentation.client.game;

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

  public void toggleRule(CityRule rule) {
    changes.playerActed();
    choices.get().switchRule(rule, !choices.get().has(rule));
  }
}
