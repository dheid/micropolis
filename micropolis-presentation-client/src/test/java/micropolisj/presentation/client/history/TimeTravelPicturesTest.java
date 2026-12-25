package micropolisj.presentation.client.history;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.maplook.GraphicsSet;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import org.junit.jupiter.api.Test;

/** The maps of the moments are drawn with the pictures of the mode the city plays in. */
class TimeTravelPicturesTest {

  private final City city = new City(new Random(1));
  private final PlayedHistory history = new PlayedHistory(() -> city, () -> true, move -> {});
  private final List<TimeTravelView> shown = new ArrayList<>();

  private GraphicsSet offeredSet(GameMode mode) {
    city.getSettings().setMode(mode);
    city.getSimulation().step().animate();
    history.stepped();
    new TimeTravelRestore(
            history,
            new SameCityHost(city),
            view -> {
              shown.add(view);
              return completedStage(Optional.empty());
            },
            new Answers(),
            new ImmediatePause(),
            new UnsavedChanges())
        .choose();
    return shown.getFirst().graphics();
  }

  @Test
  void drawsTheMomentsOfAClassicCityWithTheClassicSet() {
    assertThat(offeredSet(GameMode.CLASSIC)).isEqualTo(GraphicsSet.classic());
  }

  @Test
  void drawsTheMomentsOfAModernCityWithTheModernSet() {
    assertThat(offeredSet(GameMode.MODERN)).isEqualTo(GraphicsSet.modern());
  }
}
