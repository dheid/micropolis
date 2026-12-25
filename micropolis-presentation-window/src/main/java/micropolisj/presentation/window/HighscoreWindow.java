package micropolisj.presentation.window;

import static com.google.common.base.Preconditions.checkNotNull;

import java.net.URI;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import kotlin.Unit;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.run.CityRun;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.comparing.SettingsSwitch;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.ConfirmedRemoval;
import micropolisj.presentation.client.score.listing.ConfirmedWithdrawal;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import micropolisj.presentation.client.score.listing.NoOnlineResults;
import micropolisj.presentation.client.score.listing.RunningCity;
import micropolisj.presentation.client.score.sharing.RemoveAllModel;
import micropolisj.presentation.client.score.sharing.SharedResults;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.highscore.HighscoreDialogKt;
import micropolisj.presentation.compose.publish.PublishDialogKt;
import micropolisj.subsystem.platform.DesktopBrowser;
import org.jspecify.annotations.Nullable;

/**
 * Puts together the window of the highscores from the parts of the city being played, the kept list
 * and the online part, which a game without it has as {@code null}.
 */
@RequiredArgsConstructor
final class HighscoreWindow {

  private final KeptScores scores;

  private final @Nullable SharedResults shared;

  private final OnlineViews views;

  /**
   * What the window shows for the city being played. The list follows once it is read, so that the
   * window opens without waiting for the file.
   *
   * @param ui where the list is handed to the window
   */
  HighscoreModel modelOf(CityRun run, CityEval evaluation, Executor ui) {
    HighscoreModel model =
        new HighscoreModel(
            new RunningCity(run.getState(), evaluation.getScenario().getScenario()),
            Optional.empty(),
            shared == null ? NoOnlineResults.NONE : shared);
    scores.onceRead(model::show, ui);
    return model;
  }

  /** Removes all published results, in a game with the online part. */
  @Nullable RemoveAllModel removalOfAll(PromptDialog prompts) {
    return shared == null ? null : shared.getUnpublishing().removalOfAll(prompts);
  }

  /**
   * Opens the window and asks for the state of the published results.
   *
   * @param prompts asks before a result is removed
   * @param settings say whether the online lists may be loaded
   */
  CompletionStage<Unit> show(
      DialogHost dialogs,
      InterfaceTheme theme,
      float zoom,
      HighscoreModel model,
      PromptDialog prompts,
      UserSettings settings) {
    if (shared != null) {
      // the window shows each state as it arrives, so nothing waits for the end of the round
      shared.refresh();
    }
    ConfirmedRemoval removal =
        shared == null
            ? ConfirmedRemoval.from(prompts, scores)
            : ConfirmedRemoval.from(prompts, scores, shared.getUnpublishing());
    return HighscoreDialogKt.showHighscores(
        dialogs,
        theme,
        zoom,
        model,
        removal,
        entry -> publish(dialogs, theme, zoom, entry),
        shared == null ? null : new ConfirmedWithdrawal(prompts, shared.getUnpublishing()),
        views
            .open(
                new SettingsSwitch(settings),
                () -> model.view().reading() ? Optional.empty() : Optional.of(scores.list()))
            .orElse(null));
  }

  /** Opens the dialog that publishes a result; only a game with the online part offers it. */
  private CompletionStage<Unit> publish(
      DialogHost dialogs, InterfaceTheme theme, float zoom, ScoreEntry entry) {
    return PublishDialogKt.askPublish(
        dialogs,
        theme,
        zoom,
        checkNotNull(shared).publishing(entry),
        address -> {
          new DesktopBrowser().open(URI.create(address));
          return Unit.INSTANCE;
        });
  }
}
