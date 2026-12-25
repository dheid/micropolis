package micropolisj.presentation.window;

import java.awt.EventQueue;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import micropolisj.presentation.client.persistence.PlayerFolder;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.comparing.OnlineModel;
import micropolisj.presentation.client.score.comparing.OnlineSetting;
import micropolisj.presentation.client.score.comparing.OnlineSources;
import micropolisj.presentation.client.score.profile.GroupCode;
import micropolisj.presentation.client.score.profile.GroupMembership;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.reading.ListReader;
import micropolisj.presentation.client.score.reading.OnlineBoard;
import micropolisj.presentation.client.setting.PreferenceStore;

/**
 * Makes the view of the online lists for each window of the highscores.
 *
 * @param readers a reader of its own for each window, which asks only while the supplier says so;
 *     empty in a game without a key of the score server
 * @param preferences keeps the choices of the view
 * @param profile the country of the player, if they chose one, and their group of friends
 * @param clock tells the day and the time zone of the player
 */
record OnlineViews(
    Function<BooleanSupplier, Optional<ListReader>> readers,
    PreferenceStore preferences,
    GroupMembership profile,
    Clock clock) {

  /**
   * The views of the game. Each request runs on a virtual thread, which ends with it.
   *
   * @param clock tells the day and the time zone of the player
   */
  @SuppressWarnings("PMD.DoNotUseThreads") // a J2EE rule; a desktop game asks off its event thread
  static OnlineViews ofGame(Clock clock) {
    PreferenceStore preferences = JavaPreferenceStore.ofPlayer();
    ScoreProfile profile = new ScoreProfile(preferences, new SecureRandom());
    Executor requests = Executors.newVirtualThreadPerTaskExecutor();
    return new OnlineViews(
        online ->
            OnlineBoard.ofGame(
                    System.getProperties(),
                    PlayerFolder.find(System.getProperties()),
                    online,
                    clock,
                    requests,
                    EventQueue::invokeLater)
                .map(ListReader.class::cast),
        preferences,
        profile,
        clock);
  }

  /**
   * The view for one window, empty in a game without online lists.
   *
   * @param scores the local list, empty while it is being read
   */
  Optional<OnlineModel> open(OnlineSetting setting, Supplier<Optional<LocalScores>> scores) {
    return readers
        .apply(setting::isOn)
        .map(reader ->
            new OnlineModel(
                new OnlineSources(
                    reader,
                    setting,
                    preferences,
                    profile,
                    scores,
                    clock,
                    () -> GroupCode.create(new SecureRandom()))));
  }
}
