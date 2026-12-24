package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The kind of the district, its density and the zoom choose what is heard of the city. */
class AmbienceDensityTest {
  private static final String BIRDS = "birds-day";
  private static final String CROWD = "crowd-murmur";
  private static final String HUM = "city-hum";
  private static final String MACHINES = "machines-heavy";
  private static final String TRAFFIC_LIGHT = "traffic-light";
  private static final String TRAFFIC_DENSE = "traffic-dense";
  private static final int FAR = 8;
  private static final int MIDDLE = 16;
  private static final int CLOSE = 48;

  private final AmbienceStage stage = new AmbienceStage();

  private Map<String, Float> loopsOf(StagedDistrict district, int tileSize) {
    district.buildIn(stage.getCity());
    stage.zoomTo(tileSize);
    stage.begin();
    return stage.getOutput().getLoops();
  }

  @Test
  void hearsBirdsAndAFewCarsAtTheEdgeOfAVillage() {
    assertThat(loopsOf(StagedDistrict.VILLAGE_EDGE, MIDDLE))
        .containsOnlyKeys(BIRDS, "leaves", TRAFFIC_LIGHT);
  }

  @Test
  void hearsCarsAndTheBirdsOfTheGardensAmongHomes() {
    assertThat(loopsOf(StagedDistrict.HOMES, MIDDLE)).containsOnlyKeys(TRAFFIC_LIGHT, BIRDS);
  }

  @Test
  void hearsACarpetOfTrafficInADenseCentre() {
    assertThat(loopsOf(StagedDistrict.DENSE_CENTRE, MIDDLE))
        .containsOnlyKeys(TRAFFIC_DENSE, CROWD, HUM);
  }

  @Test
  void letsTheTrafficLeadInADenseCentre() {
    Map<String, Float> loops = loopsOf(StagedDistrict.DENSE_CENTRE, MIDDLE);

    assertThat(loops.get(TRAFFIC_DENSE)).isGreaterThan(loops.get(CROWD));
  }

  @Test
  void hearsMachinesInTheIndustry() {
    assertThat(loopsOf(StagedDistrict.INDUSTRY, MIDDLE))
        .containsOnlyKeys(MACHINES, TRAFFIC_DENSE, HUM);
  }

  @ParameterizedTest
  @EnumSource
  void meltsEverythingIntoOneHumFromAfar(StagedDistrict district) {
    assertThat(loopsOf(district, FAR)).containsKey(HUM).hasSizeBetween(1, 2);
  }

  @ParameterizedTest
  @EnumSource
  void hearsNoHumCloseUp(StagedDistrict district) {
    assertThat(loopsOf(district, CLOSE)).doesNotContainKey(HUM);
  }

  @Test
  void hearsUpToFiveLoopsFromTheMiddle() {
    assertThat(loopsOf(StagedDistrict.MIXED, MIDDLE)).hasSize(5);
  }

  @Test
  void leavesRoomForSingleSoundsCloseUp() {
    assertThat(loopsOf(StagedDistrict.MIXED, CLOSE)).hasSize(3);
  }
}
