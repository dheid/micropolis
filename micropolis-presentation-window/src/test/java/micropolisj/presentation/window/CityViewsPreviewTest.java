package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.forecast.NoPreview;
import micropolisj.presentation.client.query.ZoneAnswer;
import micropolisj.presentation.client.query.ZoneDistrict;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The preview of a building belongs to the city it was asked in. */
class CityViewsPreviewTest {
  private final Random chance = new Random(1);
  private City city = new City(chance);
  private final Queue<Runnable> work = new ArrayDeque<>();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final CityViews views = viewsOf(city, settings, () -> city, work::add);

  @BeforeEach
  void preview() {
    prepare(city);
    settings.setOptions(settings.getOptions().withToolPreview(true));
    views.previews().takes(MicropolisTool.POLICE.beginStroke(city.getToolTarget(), 10, 10));
  }

  private static void prepare(City prepared) {
    for (int x = 0; x < prepared.getCityMap().getWidth(); x++) {
      for (int y = 0; y < prepared.getCityMap().getHeight(); y++) {
        prepared.getCityMap().setTile(x, y, (char) 0);
      }
    }
    prepared.getSettings().setMode(GameMode.MODERN);
    prepared.getBudget().setTotalFunds(10_000);
  }

  @Test
  void leavesTheChanceOfThePlayedCityAsItWas() {
    Random untouched = new Random(1);
    prepare(new City(untouched));

    assertThat(chance.nextLong()).isEqualTo(untouched.nextLong());
  }

  @Test
  void showsItsCardOnTheMap() {
    assertThat(views.map().getPreviews()).isSameAs(views.previews());
  }

  @Test
  void givesWayToTheCardOfAQuery() {
    views.map().getQuery().show(answer());

    assertThat(views.previews().getState()).isEqualTo(new NoPreview());
  }

  @Test
  void letsGoOfThePreviewedCity() {
    ReleaseProbe previewed = new ReleaseProbe(city.getCityMap());
    city = new City(new Random(2));
    views.show(city);
    work.clear();

    assertThat(previewed.isReleased()).isTrue();
  }

  private static ZoneAnswer answer() {
    return new ZoneAnswer(
        1, 1, "Clear", List.of(), List.of(), List.of(), List.of(), "", ZoneDistrict.NONE);
  }

  @Test
  void endsWhenTheCityIsReplaced() {
    views.show(new City(new Random(2)));

    assertThat(views.previews().getState()).isEqualTo(new NoPreview());
  }
}
