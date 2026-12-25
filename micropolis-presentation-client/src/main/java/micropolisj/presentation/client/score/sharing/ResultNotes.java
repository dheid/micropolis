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
  private final Unpublishing unpublishing;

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
      return Optional.of(
          note(
              SharingTexts.text("highscore.online.state.sending"),
              /* publishable= */ false,
              /* removable= */ false));
    }
    Optional<Submission> publication = publication(entry);
    Optional<String> failed = unpublishing.failure(entry).map(SharingTexts::notRemoved);
    boolean removable = unpublishing.isPublished(entry);
    if (publication.map(Submission::state).orElse(SubmissionState.UNCONFIRMED)
        != SubmissionState.UNCONFIRMED) {
      Submission kept = publication.orElseThrow();
      String sentence = SharingTexts.sentence(kept, statusRound.isUnasked(kept.id()));
      return Optional.of(note(failed.orElse(sentence), /* publishable= */ false, removable));
    }
    String unconfirmed =
        publication.map(kept -> SharingTexts.sentence(kept, /* isUnasked= */ false)).orElse("");
    return unsendable
        .reason(entry, looked)
        .map(reason -> {
          Optional<String> closed = reason.map(SharingTexts::notSent).or(() -> betterOne(entry));
          return note(failed.orElse(closed.orElse(unconfirmed)), closed.isEmpty(), removable);
        });
  }

  /** Why a result is not offered that would only be removed again. */
  private Optional<String> betterOne(ScoreEntry entry) {
    return scores.list().getSubmissions().all().stream()
            .anyMatch(submission -> isNoWorse(submission, entry))
        ? Optional.of(SharingTexts.text("highscore.online.better"))
        : Optional.empty();
  }

  private static boolean isNoWorse(Submission submission, ScoreEntry entry) {
    return (submission.state() == SubmissionState.LISTED
            || submission.state() == SubmissionState.TAKEN)
        && submission.board().equals(entry.board())
        && entry.board().category().compare(submission.value(), entry.value()) <= 0;
  }

  private OnlineNote note(String sentence, boolean publishable, boolean removable) {
    boolean busy = unpublishing.isBusy();
    return new OnlineNote(sentence, publishable && !busy, removable, busy);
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
