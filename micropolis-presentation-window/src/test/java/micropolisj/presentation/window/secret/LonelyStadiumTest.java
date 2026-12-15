package micropolisj.presentation.window.secret;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.secret.Secret;
import org.junit.jupiter.api.Test;

class LonelyStadiumTest {
  private final List<Secret> found = new ArrayList<>();
  private final SecretFinder finder = new SecretFinder(found::add);
  private final City city = new City(new Random(1));

  @Test
  void noticesAStadiumWithoutResidentialZones() {
    city.getCityMap().setTile(10, 10, TileConstants.STADIUM);

    finder.scanned(city.getCityMap());

    assertThat(found).containsExactly(Secret.LONELY_STADIUM);
  }

  @Test
  void overlooksAStadiumWithNeighbours() {
    city.getCityMap().setTile(10, 10, TileConstants.STADIUM);
    city.getCityMap().setTile(20, 20, TileConstants.RZB);

    finder.scanned(city.getCityMap());

    assertThat(found).isEmpty();
  }

  @Test
  void overlooksACityWithoutAStadium() {
    finder.scanned(city.getCityMap());

    assertThat(found).isEmpty();
  }
}
