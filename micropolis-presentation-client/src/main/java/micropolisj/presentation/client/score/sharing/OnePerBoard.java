package micropolisj.presentation.client.score.sharing;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import org.jspecify.annotations.Nullable;

/**
 * One result per player and board: once a result is in a list, every other one of the player on
 * that board that is no better has to go, also one that is still to be checked. Nothing goes before
 * the better one is in the list.
 */
final class OnePerBoard {

  private OnePerBoard() {}

  /** The publications whose removal the server is owed. */
  static List<Submission> owed(List<Submission> submissions) {
    Map<ScoreBoard, Submission> listed = new LinkedHashMap<>();
    for (Submission submission : submissions) {
      if (submission.state() == SubmissionState.LISTED) {
        listed.merge(submission.board(), submission, OnePerBoard::better);
      }
    }
    return submissions.stream()
        .filter(submission -> isSurplus(submission, listed.get(submission.board())))
        .toList();
  }

  private static Submission better(Submission first, Submission second) {
    return compare(second, first) < 0 ? second : first;
  }

  private static int compare(Submission one, Submission other) {
    return one.board().category().compare(one.value(), other.value());
  }

  private static boolean isSurplus(Submission submission, @Nullable Submission listed) {
    if (listed == null || submission.equals(listed) || compare(submission, listed) < 0) {
      return false;
    }
    return mayBeInTheList(submission.state());
  }

  private static boolean mayBeInTheList(SubmissionState state) {
    return switch (state) {
      // one that was never answered may be in the list, or still waiting
      case LISTED, TAKEN, UNANSWERED -> true;
      // one that is being removed was asked for already
      case UNCONFIRMED, REFUSED, REMOVING -> false;
    };
  }
}
