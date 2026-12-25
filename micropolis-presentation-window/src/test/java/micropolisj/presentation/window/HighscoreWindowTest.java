package micropolisj.presentation.window;

import static micropolisj.presentation.window.WindowsWithoutLists.WITHOUT_LISTS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.dialog.DialogHost;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HighscoreWindowTest {

  @TempDir private Path folder;

  private final Queue<Runnable> writer = new ArrayDeque<>();

  private HighscoreModel modelWithUnreadList() {
    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), writer::add);
    City city = new City(new Random(1));
    return new HighscoreWindow(scores, /* shared= */ null, WITHOUT_LISTS)
        .modelOf(city.getRun(), city.getEvaluation(), Runnable::run);
  }

  private void read() {
    while (!writer.isEmpty()) {
      writer.remove().run();
    }
  }

  @Test
  void opensWithoutWaitingForTheList() {
    assertThat(modelWithUnreadList().view().reading()).isTrue();
  }

  @Test
  void showsTheListOnceItIsRead() {
    HighscoreModel model = modelWithUnreadList();

    read();

    assertThat(model.view().reading()).isFalse();
  }

  @Test
  void opensWithAListThatWasReadBefore() {
    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), Runnable::run);
    City city = new City(new Random(1));

    HighscoreModel model =
        new HighscoreWindow(scores, /* shared= */ null, WITHOUT_LISTS)
            .modelOf(city.getRun(), city.getEvaluation(), writer::add);

    assertThat(model.view().reading()).isFalse();
  }

  @Test
  void opensItsDialog() {
    DialogHost dialogs = new DialogHost();

    new HighscoreWindow(
            new KeptScores(folder, Clock.systemUTC(), writer::add),
            /* shared= */ null,
            WITHOUT_LISTS)
        .show(
            dialogs,
            InterfaceTheme.LIGHT,
            1f,
            modelWithUnreadList(),
            spec -> CompletableFuture.completedStage(0),
            new UserSettings(new FakePreferenceStore()));

    assertThat(dialogs.dialogs()).hasSize(1);
  }

  @Test
  void makesAReaderForTheOnlineListsOfItsDialog() {
    List<BooleanSupplier> readers = new ArrayList<>();
    OnlineViews views =
        new OnlineViews(
            online -> {
              readers.add(online);
              return Optional.of(new SilentReader());
            },
            new FakePreferenceStore(),
            new ScoreProfile(new FakePreferenceStore(), new Random(1)),
            Clock.systemUTC());

    new HighscoreWindow(
            new KeptScores(folder, Clock.systemUTC(), writer::add), /* shared= */ null, views)
        .show(
            new DialogHost(),
            InterfaceTheme.LIGHT,
            1f,
            modelWithUnreadList(),
            spec -> CompletableFuture.completedStage(0),
            new UserSettings(new FakePreferenceStore()));

    assertThat(readers).hasSize(1);
  }
}
