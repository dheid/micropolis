package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ZoomOutSamplingTest {
  @ParameterizedTest
  @ValueSource(doubles = {16, 32, 100.5})
  void readsOnePointFromTileSizeSixteenUp(double tileSize) {
    assertThat(ZoomOutSampling.samplesPerAxis(tileSize)).isEqualTo(1);
  }

  @ParameterizedTest
  @ValueSource(doubles = {8, 12, 15.9})
  void readsTwoPointsPerAxisDownToEight(double tileSize) {
    assertThat(ZoomOutSampling.samplesPerAxis(tileSize)).isEqualTo(2);
  }

  @ParameterizedTest
  @ValueSource(doubles = {7.9, 4, 1, 0.25})
  void readsFourPointsPerAxisBelowEight(double tileSize) {
    assertThat(ZoomOutSampling.samplesPerAxis(tileSize)).isEqualTo(ZoomOutSampling.MAX_SAMPLES);
  }

  @ParameterizedTest
  @CsvSource({"16,1", "8,4", "4,16"})
  void countsTheTapsOfAPixel(double tileSize, int taps) {
    assertThat(ZoomOutSampling.tapsPerPixel(tileSize)).isEqualTo(taps);
  }

  @ParameterizedTest
  @ValueSource(doubles = {0, -1, Double.NaN})
  void refusesATileWithoutSize(double tileSize) {
    assertThatThrownBy(() -> ZoomOutSampling.samplesPerAxis(tileSize))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
