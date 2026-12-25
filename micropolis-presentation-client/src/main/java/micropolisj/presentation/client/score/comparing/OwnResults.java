package micropolisj.presentation.client.score.comparing;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.reading.OwnResult;

/** The result of the player that a list is asked about: the best one of the board. */
final class OwnResults {

  private OwnResults() {}

  static Optional<ScoreEntry> best(Optional<LocalScores> scores, ScoreBoard board) {
    return scores.flatMap(list -> list.entries(board).stream().findFirst());
  }

  /** Its value, with the ids of every publication of the board that may be in a list. */
  static Optional<OwnResult> asked(Optional<LocalScores> scores, ScoreBoard board) {
    return best(scores, board)
        .map(entry -> new OwnResult(entry.value(), ids(scores.orElseThrow(), board)));
  }

  private static Set<String> ids(LocalScores scores, ScoreBoard board) {
    return scores.getSubmissions().all().stream()
        .filter(submission -> submission.board().equals(board))
        .filter(submission -> submission.state() != SubmissionState.REFUSED)
        .map(Submission::id)
        .collect(Collectors.toUnmodifiableSet());
  }
}
