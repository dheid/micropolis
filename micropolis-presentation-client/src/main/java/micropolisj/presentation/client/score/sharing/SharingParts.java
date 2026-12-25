package micropolisj.presentation.client.score.sharing;

import java.security.SecureRandom;
import java.time.Clock;
import java.util.concurrent.Executor;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.publishing.Publisher;
import micropolisj.presentation.client.score.publishing.ScoreService;
import micropolisj.presentation.client.score.publishing.Sender;

/** Puts together the parts of the published results. */
final class SharingParts {

  private SharingParts() {}

  static SharedResults assemble(
      KeptScores scores,
      ScoreService service,
      ScoreProfile profile,
      Sender sender,
      Clock clock,
      Executor ui) {
    Publisher publisher = new Publisher(scores, service, sender, new SecureRandom(), clock, ui);
    PublishQueue queue = new PublishQueue(publisher, ui);
    Withdrawal withdrawal = new Withdrawal(scores, service, clock, ui);
    StatusRound statusRound =
        new StatusRound(
            scores,
            service,
            new OwedRemovals(scores, withdrawal, ui),
            new StatusAnswers(scores, clock),
            ui);
    Unsendable unsendable = new Unsendable(scores.getRecords(), sender.gameVersion(), ui);
    ChangeListeners changes = new ChangeListeners();
    Unpublishing unpublishing = new Unpublishing(scores, withdrawal, clock, ui, changes);
    return new SharedResults(
        scores,
        profile,
        sender,
        clock,
        ui,
        queue,
        statusRound,
        unsendable,
        new ResultNotes(scores, queue, statusRound, unsendable, unpublishing),
        unpublishing,
        changes);
  }
}
