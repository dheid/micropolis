package micropolisj.presentation.window;

import java.awt.EventQueue;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.Executor;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.publishing.HttpScoreService;
import micropolisj.presentation.client.score.publishing.OnlineKeys;
import micropolisj.presentation.client.score.publishing.Sender;
import micropolisj.presentation.client.score.sharing.SharedResults;
import org.jspecify.annotations.Nullable;

/** Puts together the part of the highscores that talks to the score server. */
final class OnlineLists {
  private OnlineLists() {}

  /**
   * The online part of the game, {@code null} if the game was built without a key of the score
   * server: it then shows nothing of it and asks nothing.
   *
   * @param requests runs the requests one after the other, away from the event thread
   */
  static @Nullable SharedResults ofGame(KeptScores scores, Executor requests, Clock clock) {
    List<PublicKey> keys = OnlineKeys.ofGame();
    if (keys.isEmpty()) {
      return null;
    }
    ScoreProfile profile = new ScoreProfile(JavaPreferenceStore.ofPlayer(), new SecureRandom());
    return SharedResults.create(
        scores,
        HttpScoreService.ofGame(System.getProperties(), keys, requests),
        profile,
        new Sender(profile, BuildInfo.current().version(), Platform.DESKTOP),
        clock,
        EventQueue::invokeLater);
  }
}
