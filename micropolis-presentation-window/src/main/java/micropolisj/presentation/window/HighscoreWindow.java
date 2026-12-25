package micropolisj.presentation.window;

import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import kotlin.Unit;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.run.CityRun;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.ConfirmedRemoval;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import micropolisj.presentation.client.score.listing.RunningCity;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.highscore.HighscoreDialogKt;

/**
 * Puts together the window of the highscores from the parts of the city being played and the kept
 * list.
 */
final class HighscoreWindow {
  private HighscoreWindow() {}

  /**
   * What the window shows for the city being played. The list follows once it is read, so that the
   * window opens without waiting for the file.
   *
   * @param ui where the list is handed to the window
   */
  static HighscoreModel modelOf(CityRun run, CityEval evaluation, KeptScores scores, Executor ui) {
    HighscoreModel model =
        new HighscoreModel(new RunningCity(run.getState(), evaluation.getScenario().getScenario()));
    scores.whenRead(model::show, ui);
    return model;
  }

  /**
   * Opens the window.
   *
   * @param prompts asks before a result is removed from {@code scores}
   */
  static CompletionStage<Unit> show(
      DialogHost dialogs,
      InterfaceTheme theme,
      float zoom,
      HighscoreModel model,
      PromptDialog prompts,
      KeptScores scores) {
    return HighscoreDialogKt.showHighscores(
        dialogs, theme, zoom, model, ConfirmedRemoval.from(prompts, scores));
  }
}
