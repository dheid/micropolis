package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class TrainStationHeightTest {

  @Test
  void theWholeTrainStationCastsAShadow() {
    assertThat(TileHeights.heightOf(TileConstants.TRAIN_STATION - 4)).isPositive();
  }
}
