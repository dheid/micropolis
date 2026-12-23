package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.tutorial.EndReason;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.LessonAccounts;
import micropolisj.presentation.client.tutorial.LessonCity;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.TutorialEnd;
import micropolisj.testing.ReleaseProbe;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** A lesson belongs to the city it began in. */
@NullMarked
class CityViewsTutorialTest {
  private static final Lesson LESSON =
      new Lesson("lesson", List.of(new LessonStep("step", null, city -> false, List.of())));

  private static ShownViews showACityWithALesson() {
    City city = new City(new Random(1));
    city.getSettings().setMode(GameMode.MODERN);
    CityViews views = viewsOf(city);
    views
        .tutorial()
        .start(
            LESSON,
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
    return new ShownViews(views, new ReleaseProbe(city.getCityMap()));
  }

  @Test
  void endsTheLessonWhenAnotherCityIsShown() {
    CityViews views = showACityWithALesson().views();

    views.show(new City(new Random(2)));

    assertThat(views.tutorial().getEnd())
        .contains(new TutorialEnd(LESSON, EndReason.CITY_REPLACED));
  }

  @Test
  void releasesTheMapOfTheLesson() {
    ShownViews shown = showACityWithALesson();

    shown.views().show(new City(new Random(2)));

    assertThat(shown.city().isReleased()).isTrue();
  }
}
