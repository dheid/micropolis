package micropolisj.presentation.client.score.sharing;

import java.util.List;
import java.util.concurrent.Executor;
import micropolisj.presentation.client.prompt.HighscoreSpecs;
import micropolisj.presentation.client.prompt.PromptAnswers;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpecs;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * Removes all published results of the player after one question, and says in one sentence what
 * came of it. Only the thread of the user interface may use it.
 */
public final class RemoveAllModel {

  private final Unpublishing unpublishing;
  private final PromptDialog dialog;
  private final ChangeListeners changes;

  /** Whether the file is read, before which nothing is known of publications. */
  private boolean read;

  /** Set while the question is open, so that it is not asked twice. */
  private boolean asking;

  private String sentence = "";

  RemoveAllModel(
      Unpublishing unpublishing,
      KeptScores scores,
      PromptDialog dialog,
      Executor ui,
      ChangeListeners changes) {
    this.unpublishing = unpublishing;
    this.dialog = dialog;
    this.changes = changes;
    scores.onceRead(
        list -> {
          read = true;
          changes.run();
        },
        ui);
  }

  public RemoveAllView view() {
    int count = read ? unpublishing.removable().size() : 0;
    return new RemoveAllView(
        count > 0 || !sentence.isEmpty(), count > 0 && !asking && !unpublishing.isBusy(), sentence);
  }

  /** Asks, and removes them if the player says so. */
  public void press() {
    if (!view().enabled()) {
      return;
    }
    asking = true;
    changes.run();
    dialog
        .ask(
            new HighscoreSpecs(new PromptSpecs(GuiStrings.STRINGS), GuiStrings.STRINGS)
                .unpublishingAll(unpublishing.removable().size()))
        .thenAccept(button -> {
          asking = false;
          if (PromptAnswers.isConfirmed(button)) {
            removeAll();
          } else {
            changes.run();
          }
        })
        .exceptionally(e -> null);
  }

  /** Calls the listener after every change; the result ends the subscription. */
  public Runnable subscribe(Runnable listener) {
    return changes.subscribe(listener);
  }

  private void removeAll() {
    List<Submission> wanted = unpublishing.removable();
    sentence = "";
    unpublishing
        .inTurn(wanted, answers -> sentence = outcome(wanted.size(), answers))
        .exceptionally(e -> List.of());
  }

  private static String outcome(int wanted, List<ServerAnswer> answers) {
    int removed = (int) answers.stream().filter(answer -> answer == ServerAnswer.TAKEN).count();
    String key = "highscore.unpublish.all.";
    if (removed == wanted) {
      return SharingTexts.text(key + "done", removed);
    }
    return removed == 0
        ? SharingTexts.text(key + "none", wanted)
        : SharingTexts.text(key + "some", removed, wanted - removed);
  }
}
