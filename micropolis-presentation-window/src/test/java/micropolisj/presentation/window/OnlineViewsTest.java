package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.BooleanSupplier;
import micropolisj.presentation.client.score.comparing.SettingsSwitch;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;

class OnlineViewsTest {

  private final UserSettings settings = new UserSettings(new FakePreferenceStore());

  private final List<BooleanSupplier> allowed = new ArrayList<>();

  private OnlineViews withKey() {
    return new OnlineViews(
        online -> {
          allowed.add(online);
          return Optional.of(new SilentReader());
        },
        new FakePreferenceStore(),
        new ScoreProfile(new FakePreferenceStore(), new Random(1)),
        Clock.systemUTC());
  }

  @Test
  void givesNoViewInAGameWithoutAKey() {
    OnlineViews views =
        new OnlineViews(
            online -> Optional.empty(),
            new FakePreferenceStore(),
            new ScoreProfile(new FakePreferenceStore(), new Random(1)),
            Clock.systemUTC());

    assertThat(views.open(new SettingsSwitch(settings), Optional::empty)).isEmpty();
  }

  @Test
  void givesAViewWhereTheGameHasAKey() {
    assertThat(withKey().open(new SettingsSwitch(settings), Optional::empty)).isPresent();
  }

  @Test
  void letsTheReaderAskOnlyWhileTheSettingIsOn() {
    withKey().open(new SettingsSwitch(settings), Optional::empty);
    settings.setOptions(settings.getOptions().withOnlineScores(true));

    assertThat(allowed).singleElement().matches(BooleanSupplier::getAsBoolean);
  }
}
