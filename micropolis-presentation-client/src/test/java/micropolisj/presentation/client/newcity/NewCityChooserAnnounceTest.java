package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Which maps the "new city" window announces as newly made. */
class NewCityChooserAnnounceTest {
  private final List<Integer> announced = new ArrayList<>();

  private final NewCityChooser chooser =
      new NewCityChooser(
          new GeneratedMaps(
              () -> new City(new Random(1)), () -> GameMode.CLASSIC, (city, name) -> {}, () -> 1L),
          GameLevel.MIN_LEVEL,
          /* showCancelOption= */ true,
          () -> {});

  private void listen() {
    chooser.announceMaps(() -> announced.add(chooser.getMapNumber()));
  }

  @Test
  void announcesTheMapShownFirst() {
    listen();

    assertThat(announced).containsExactly(1);
  }

  @Test
  void announcesANewlyGeneratedMapAsItIsShown() {
    listen();
    chooser.showGenerated(chooser.generateMap());

    assertThat(announced).containsExactly(1, 2);
  }

  @Test
  void doesNotAnnounceAMapThatWasShownBefore() {
    listen();
    chooser.showGenerated(chooser.generateMap());
    chooser.showPrevious();
    chooser.showReadyNext();

    assertThat(announced).containsExactly(1, 2);
  }
}
