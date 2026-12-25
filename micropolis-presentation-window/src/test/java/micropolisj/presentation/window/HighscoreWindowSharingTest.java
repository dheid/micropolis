package micropolisj.presentation.window;

import static micropolisj.presentation.window.WindowsWithoutLists.WITHOUT_LISTS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.publishing.Sender;
import micropolisj.presentation.client.score.sharing.RemoveAllModel;
import micropolisj.presentation.client.score.sharing.SharedResults;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.dialog.DialogHost;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The window with the online part, for a result that was sent and waits to be checked. */
class HighscoreWindowSharingTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), ZoneOffset.UTC);

  @TempDir private Path folder;

  private final List<String> requests = new ArrayList<>();

  private HighscoreWindow window() {
    KeptScores scores = new KeptScores(folder, CLOCK, Runnable::run);
    WaitingResult.keepIn(scores);
    ScoreProfile profile = new ScoreProfile(new FakePreferenceStore(), new Random(1));
    return new HighscoreWindow(
        scores,
        SharedResults.create(
            scores,
            new CountingScoreService(requests),
            profile,
            new Sender(profile, "3.1.0", Platform.DESKTOP),
            CLOCK,
            Runnable::run),
        WITHOUT_LISTS);
  }

  private static HighscoreModel modelOf(HighscoreWindow window) {
    City city = new City(new Random(1));
    return window.modelOf(city.getRun(), city.getEvaluation(), Runnable::run);
  }

  @Test
  void saysInTheRowThatTheResultWaits() {
    assertThat(modelOf(window()).view().rows())
        .extracting("online")
        .containsExactly("Being Checked");
  }

  @Test
  void asksTheServerNothingBeforeTheWindowIsShown() {
    modelOf(window());

    assertThat(requests).isEmpty();
  }

  @Test
  void asksForTheStateWhenTheWindowIsShown() {
    HighscoreWindow window = window();

    window.show(
        new DialogHost(),
        InterfaceTheme.LIGHT,
        1f,
        modelOf(window),
        spec -> CompletableFuture.completedStage(0),
        new UserSettings(new FakePreferenceStore()));

    assertThat(requests).containsExactly("status");
  }

  @Test
  void offersTheSettingsToRemoveWhatIsPublished() {
    RemoveAllModel removal = window().removalOfAll(spec -> CompletableFuture.completedStage(0));

    assertThat(removal).extracting(model -> model.view().shown()).isEqualTo(true);
  }
}
