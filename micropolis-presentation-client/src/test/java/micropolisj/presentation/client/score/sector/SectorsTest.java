package micropolisj.presentation.client.score.sector;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SectorsTest {

  private static final List<Integer> STEEP = List.of(0, 100, 200, 300, 400, 500);
  private static final List<Integer> FLAT = List.of(0, 80, 160, 240, 320, 400);

  @Test
  void callsTheSteeperCourseARecord() {
    assertThat(Sectors.isNewRecord(STEEP, List.of(FLAT), 5)).isTrue();
  }

  @Test
  void callsTheFlatterCourseNoRecord() {
    assertThat(Sectors.isNewRecord(FLAT, List.of(STEEP), 5)).isFalse();
  }

  @Test
  void callsNothingARecordWithoutACourseToCompareWith() {
    assertThat(Sectors.isNewRecord(STEEP, List.of(), 5)).isFalse();
  }

  @Test
  void leavesOutCoursesThatEndWithinTheSector() {
    assertThat(Sectors.isNewRecord(STEEP, List.of(List.of(1, 2)), 5)).isFalse();
  }

  @Test
  void measuresALaterSectorFromItsStart() {
    List<Integer> own = List.of(0, 0, 0, 0, 900, 900, 900, 900, 900, 1000);
    List<Integer> other = List.of(0, 0, 0, 0, 0, 0, 0, 0, 0, 200);

    assertThat(Sectors.isNewRecord(own, List.of(other), 10)).isFalse();
  }

  @Test
  void callsAnEqualGainNoRecord() {
    assertThat(Sectors.isNewRecord(STEEP, List.of(STEEP), 5)).isFalse();
  }

  @Test
  void callsALossNoRecordHoweverSmall() {
    List<Integer> own = List.of(0, 0, 0, 0, 900, 0, 0, 0, 0, 800);
    List<Integer> worse = List.of(0, 0, 0, 0, 900, 0, 0, 0, 0, 100);

    assertThat(Sectors.isNewRecord(own, List.of(worse), 10)).isFalse();
  }
}
