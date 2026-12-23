package micropolisj.presentation.client.hint;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Locale;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.notification.MessageLine;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.Notice;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.notification.NotificationView;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.LessonAccounts;
import micropolisj.presentation.client.tutorial.LessonCity;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.Tutorial;

/** A flat modern city whose new mayor has not read a hint yet, wired as in the window. */
@Getter
final class HintTown {
  private static final int FRAMES_OF_TWO_YEARS = 3200;

  private final FakePreferenceStore preferences = new FakePreferenceStore();
  private final UserSettings settings;
  private final City city;
  private final NotificationBoard board;
  private final MessageLog log = new MessageLog();
  private final Tutorial tutorial = new Tutorial();
  private final Hints hints;

  HintTown() {
    Locale.setDefault(Locale.ENGLISH);
    settings = new UserSettings(preferences);
    city = HintSite.flatCity();
    board = HintSite.boardOf(city);
    hints = Hints.watching(settings, board, log, tutorial, HintSite.watched(city));
  }

  /** The monthly census of the city. */
  void census() {
    hints.censusChanged();
  }

  void runTwoYears() {
    for (int i = 0; i < FRAMES_OF_TWO_YEARS; i++) {
      city.getSimulation().step().animate();
    }
  }

  /** The player closes the notice and two censuses pass. */
  void closeAndWait() {
    board.dismiss();
    census();
    census();
  }

  Notice notice() {
    return checkNotNull(board.getView()).notice();
  }

  String title() {
    NotificationView view = board.getView();
    return view == null ? "" : view.notice().title();
  }

  List<String> lines() {
    return log.lines().stream().map(MessageLine::text).toList();
  }

  void readAllBut(Hint wanted) {
    for (Hint hint : Hint.values()) {
      if (hint != wanted) {
        settings.rememberHint(hint.name());
      }
    }
  }

  /** Starts a lesson of one step that the player never does. */
  void startLesson(String key) {
    tutorial.start(
        new Lesson(key, List.of(new LessonStep("step", null, readings -> false, List.of()))),
        new LessonCity(
            city.getCityMap(),
            city.getZoneQuery(),
            city.getPopulation(),
            city.getBudget()::getTotalFunds,
            city.getSimulation().time()::getCityTime,
            city.getSettings()::getOptions,
            city.getCityEvents(),
            city.getMapSource().overlays(),
            new LessonAccounts(
                city.getBudgetNumbers(), city.getBudget(), city.getBudget().getLoan())));
  }
}
