package micropolisj.presentation.window;

import java.time.Clock;
import java.util.Optional;
import java.util.Random;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.setting.FakePreferenceStore;

/** What a game without a key of the score server gives the window of the highscores. */
final class WindowsWithoutLists {

  static final OnlineViews WITHOUT_LISTS =
      new OnlineViews(
          online -> Optional.empty(),
          new FakePreferenceStore(),
          new ScoreProfile(new FakePreferenceStore(), new Random(1)),
          Clock.systemUTC());

  private WindowsWithoutLists() {}
}
