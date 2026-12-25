package micropolisj.presentation.client.score.publishing;

import com.google.common.io.BaseEncoding;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.Submissions;
import micropolisj.presentation.client.score.keeping.KeptRecord;
import micropolisj.presentation.client.score.keeping.KeptScores;

/**
 * Publishes a result when the player presses the button, and only then: it sends nothing by itself
 * and repeats nothing. The id and the deletion key are on disk before the run leaves the computer.
 */
@RequiredArgsConstructor
public final class Publisher {

  private static final int DELETION_KEY_BYTES = 32;

  private final KeptScores scores;
  private final ScoreService service;
  private final Sender sender;
  private final SecureRandom random;

  /** Tells the day of a publication. */
  private final Clock clock;

  /** The thread of the user interface, which alone uses the list. */
  private final Executor ui;

  /**
   * Sends the result. A publication of which it is not known whether it arrived is sent again with
   * its id; any other one gets a new id and a new deletion key. Call it on the thread of the user
   * interface, and not again before it is done.
   */
  public CompletionStage<PublishOutcome> publish(ScoreEntry entry) {
    return publish(entry, senderNow());
  }

  /**
   * Sends the result with the name, country and group of an earlier moment, as for a result that
   * had to wait for another one.
   */
  public CompletionStage<PublishOutcome> publish(ScoreEntry entry, Sender pressed) {
    return scores
        .getRecords()
        .read(entry)
        .thenComposeAsync(record -> send(entry, record, pressed), ui);
  }

  /** Who publishes, with the profile as it is now. */
  public Sender senderNow() {
    return sender.asPressed();
  }

  private CompletionStage<PublishOutcome> send(
      ScoreEntry entry, KeptRecord record, Sender pressed) {
    Submissions submissions = scores.list().getSubmissions();
    Optional<Submission> open = submissions.unconfirmed(entry);
    Submission submission = open.orElseGet(() -> newSubmission(entry));
    return switch (ScoreParcel.pack(entry, record, pressed, submission)) {
      case NotSent reason -> CompletableFuture.completedFuture(reason);
      case ScoreParcel parcel -> {
        Submission sent = submission.withSent(today());
        submissions.keep(sent);
        yield scores
            .saveAndTell()
            .thenComposeAsync(
                written ->
                    written
                        ? deliver(parcel, sent, open.isEmpty())
                        : notSaved(sent, open.isEmpty()),
                ui);
      }
    };
  }

  private CompletionStage<PublishOutcome> deliver(
      ScoreParcel parcel, Submission submission, boolean first) {
    return service.submit(parcel).thenApplyAsync(answer -> note(answer, submission, first), ui);
  }

  private CompletionStage<PublishOutcome> notSaved(Submission submission, boolean first) {
    if (first) {
      scores.list().getSubmissions().forget(submission);
    }
    return CompletableFuture.completedFuture(NotSent.NOT_SAVED);
  }

  private PublishOutcome note(ServerAnswer answer, Submission submission, boolean first) {
    Submissions submissions = scores.list().getSubmissions();
    if (answer == ServerAnswer.TAKEN) {
      submissions.keep(submission.withState(SubmissionState.TAKEN));
      scores.save();
    } else if (answer == ServerAnswer.REFUSED && first) {
      // nothing of it is on the server; a refused repeat says nothing about the first attempt
      submissions.forget(submission);
      scores.save();
    }
    return answer;
  }

  private LocalDate today() {
    return LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
  }

  private Submission newSubmission(ScoreEntry entry) {
    byte[] secret = new byte[DELETION_KEY_BYTES];
    random.nextBytes(secret);
    return new Submission(
        entry.runId(),
        entry.board(),
        entry.value(),
        UUID.randomUUID().toString(),
        BaseEncoding.base16().lowerCase().encode(secret),
        SubmissionState.UNCONFIRMED);
  }
}
