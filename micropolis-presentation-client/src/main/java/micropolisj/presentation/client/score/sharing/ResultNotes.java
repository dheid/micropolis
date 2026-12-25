package micropolisj.presentation.client.score.sharing;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.OnlineNote;

/** What the game says about one result: how its publication stands, or why there can be none. */
@RequiredArgsConstructor
final class ResultNotes {

  private final KeptScores scores;
  private final PublishQueue queue;
  private final StatusRound statusRound;
  private final Unsendable unsendable;

  /** The state in a few words, empty for a result that was never sent. */
  Optional<String> word(ScoreEntry entry) {
    if (queue.isSending(entry)) {
      return Optional.of(SharingTexts.text("highscore.online.word.sending"));
    }
    return publication(entry).map(SharingTexts::word);
  }

  /**
   * What the details say.
   *
   * @param looked runs once a record is read that was not there at once
   */
  Optional<OnlineNote> detail(ScoreEntry entry, Runnable looked) {
    if (queue.isSending(entry)) {
      return Optional.of(closed(SharingTexts.text("highscore.online.state.sending")));
    }
    Optional<Submission> publication = publication(entry);
    if (publication.map(Submission::state).orElse(SubmissionState.UNCONFIRMED)
        != SubmissionState.UNCONFIRMED) {
      Submission kept = publication.orElseThrow();
      return Optional.of(closed(SharingTexts.sentence(kept, statusRound.isUnasked(kept.id()))));
    }
    String unconfirmed =
        publication.map(kept -> SharingTexts.sentence(kept, /* isUnasked= */ false)).orElse("");
    return unsendable
        .reason(entry, looked)
        .map(reason ->
            reason
                .map(why -> closed(SharingTexts.notSent(why)))
                .orElseGet(() -> new OnlineNote(unconfirmed, /* publishable= */ true)));
  }

  private static OnlineNote closed(String sentence) {
    return new OnlineNote(sentence, /* publishable= */ false);
  }

  /** The publication that says most about the result. */
  private Optional<Submission> publication(ScoreEntry entry) {
    List<Submission> all = scores.list().getSubmissions().allOf(entry);
    return all.stream()
        .filter(submission -> submission.state() != SubmissionState.UNCONFIRMED)
        .findFirst()
        .or(() -> all.stream().findFirst());
  }
}
