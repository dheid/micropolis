package micropolisj.presentation.window;

import java.time.Clock;
import java.util.Optional;
import micropolisj.presentation.client.setting.FakePreferenceStore;

/** What a game without a key of the score server gives the window of the highscores. */
final class WindowsWithoutLists {

  static final OnlineViews WITHOUT_LISTS =
      new OnlineViews(
          online -> Optional.empty(),
          new FakePreferenceStore(),
          Optional::empty,
          Clock.systemUTC());

  private WindowsWithoutLists() {}
}
