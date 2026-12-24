package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

/** The single cars that pass close up, heard for ten minutes. */
class NearCarsTest {
  private static final int TEN_MINUTES = 600;
  private static final int CLOSE = 48;
  private static final int MIDDLE = 16;
  private static final int PLAIN_ROAD = 66;
  private static final int LIGHT_TRAFFIC = 80;
  private static final int DENSE_TRAFFIC = 144;

  /** A column in the middle of the 14 tiles that are in view close up. */
  private static final int MIDDLE_COLUMN = 6;

  private final AmbienceStage stage = new AmbienceStage();

  private List<String> passesOver(int tile) {
    stage.getCity().buildEverywhere(tile);
    return listen();
  }

  private List<String> passesAlongOneRoad(int tile) {
    stage.getCity().build(tile, MIDDLE_COLUMN, MIDDLE_COLUMN + 1);
    return listen();
  }

  private List<String> listen() {
    stage.zoomTo(CLOSE);
    stage.begin();
    stage.pass(TEN_MINUTES);
    return stage.getOutput().getPasses();
  }

  @Test
  void hearsNoCarOnAnEmptyRoad() {
    assertThat(passesOver(PLAIN_ROAD)).isEmpty();
  }

  @Test
  void hearsCarsPassOneByOneCloseUp() {
    assertThat(passesAlongOneRoad(LIGHT_TRAFFIC)).contains("car-pass");
  }

  @Test
  void hearsABusNowAndThen() {
    assertThat(passesOver(DENSE_TRAFFIC)).contains("bus-pass");
  }

  @Test
  void hearsNoSingleCarFromTheMiddle() {
    stage.getCity().buildEverywhere(DENSE_TRAFFIC);
    stage.zoomTo(MIDDLE);
    stage.begin();
    stage.pass(TEN_MINUTES);

    assertThat(stage.getOutput().getPasses()).isEmpty();
  }

  @Test
  void letsALittleTrafficPassNowAndThen() {
    assertThat(passesAlongOneRoad(LIGHT_TRAFFIC)).hasSizeBetween(50, 110);
  }

  @Test
  void letsDenseTrafficPassMoreOften() {
    assertThat(passesOver(DENSE_TRAFFIC)).hasSizeBetween(250, 320);
  }

  @Test
  void hearsFewerCarsAtNight() {
    stage.setLight(MapLight.NIGHT);

    assertThat(passesOver(DENSE_TRAFFIC)).hasSizeBetween(100, 200);
  }
}
