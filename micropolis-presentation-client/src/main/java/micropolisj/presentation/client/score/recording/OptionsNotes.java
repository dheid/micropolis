package micropolisj.presentation.client.score.recording;

import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.run.RunState;

/** The options as moves note them. */
final class OptionsNotes {

  private OptionsNotes() {}

  /** A replay gives a new city the level, mode and rules of its run, and leaves the rest. */
  static OptionsMove founding(RunState run) {
    return moveTo(
        CityOptions.initial()
            .withGameLevel(run.level())
            .withMode(run.mode())
            .withRules(run.rules()));
  }

  static OptionsMove moveTo(CityOptions options) {
    return new OptionsMove(
        options.autoBulldoze(),
        options.autoBudget(),
        options.autoGo(),
        options.simSpeed(),
        options.noDisasters(),
        options.gameLevel(),
        options.mode(),
        options.rules());
  }
}
