package micropolisj.gameplay.statistics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.foundation.map.LandmarkTiles;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class LandmarkTest {

  @Test
  void thereIsOneForEachCityClass() {
    assertThat(Arrays.stream(Landmark.values()).map(Landmark::getMilestone))
        .containsExactlyElementsOf(
            Arrays.stream(ChronicleEvent.values()).filter(e -> e.getCitizens() > 0).toList());
  }

  @ParameterizedTest
  @EnumSource
  void hasALandmarkTile(Landmark landmark) {
    assertThat(LandmarkTiles.isLandmark(landmark.getTile())).isTrue();
  }
}
