package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** The hints are about the city that is shown. */
@NullMarked
class CityViewsHintTest {
  @Test
  void explainsWhatHappensInTheCityThatIsShownNow() {
    UserSettings settings = new UserSettings(new FakePreferenceStore());
    CityViews views = viewsOf(new City(new Random(2)), settings);
    City next = HintCity.withDarkHomes();

    views.show(next);
    HintCity.run(next);

    assertThat(settings.getSeenHints()).contains("UNPOWERED_ZONE");
  }
}
