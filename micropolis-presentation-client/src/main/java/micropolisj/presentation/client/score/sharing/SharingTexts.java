package micropolisj.presentation.client.score.sharing;

import java.text.MessageFormat;
import java.util.Arrays;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.publishing.NotSent;
import micropolisj.presentation.client.score.publishing.PublishOutcome;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import micropolisj.presentation.client.text.GuiStrings;

/** The words about publishing. */
final class SharingTexts {

  private SharingTexts() {}

  static String text(String key, Object... arguments) {
    String pattern = GuiStrings.STRINGS.getString(key);
    // only a text with placeholders is a pattern; in any other one an apostrophe stays
    return arguments.length == 0 ? pattern : MessageFormat.format(pattern, arguments);
  }

  /** The state in a few words, for the row of the result. */
  static String word(Submission submission) {
    String key = "highscore.online.word." + submission.state().name();
    return submission.state() == SubmissionState.REFUSED
        ? text(key, text("highscore.online.short." + reason(submission)))
        : text(key);
  }

  /**
   * The state and what to do next.
   *
   * @param isUnasked whether the server could not be asked about it just now
   */
  static String sentence(Submission submission, boolean isUnasked) {
    String state = submission.state().name();
    if (submission.state() == SubmissionState.REFUSED) {
      return text(
          "highscore.online.state." + state,
          text("highscore.online.refused." + reason(submission)));
    }
    boolean waits = submission.state() == SubmissionState.TAKEN;
    return text("highscore.online.state." + (waits && isUnasked ? "unasked" : state));
  }

  static String notSent(NotSent reason) {
    return text("highscore.publish.notsent." + reason.name());
  }

  static String outcome(PublishOutcome outcome) {
    return switch (outcome) {
      case NotSent reason -> notSent(reason);
      case ServerAnswer answer -> text("highscore.publish.answer." + answer.name());
    };
  }

  static String notRemoved(ServerAnswer answer) {
    return text("highscore.unpublish.answer." + answer.name());
  }

  /** The name of the reason, or that this game does not know it. */
  private static String reason(Submission submission) {
    return Arrays.stream(RefusalReason.values())
        .map(Enum::name)
        .filter(name -> name.equals(submission.reason()))
        .findFirst()
        .orElse("UNKNOWN");
  }
}
