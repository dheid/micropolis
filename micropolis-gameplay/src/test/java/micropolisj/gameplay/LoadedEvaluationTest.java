package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The evaluation of a loaded city shows its numbers at once, not zeros until the first week. */
class LoadedEvaluationTest {

  private City opened;

  @BeforeEach
  void openSavedCity() throws IOException {
    City saved = TestTown.town(5);
    TestTown.tick(saved, 60_000);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    saved.getStorage().save(bytes);
    opened = TestTown.flatCity(5);
    opened.getStorage().open(new ByteArrayInputStream(bytes.toByteArray()));
  }

  @Test
  void showsThePopulationOfTheLoadedCity() {
    assertThat(opened.getEvaluation().getCityPop()).isPositive();
  }

  @Test
  void showsAnApprovalOfTheLoadedCity() {
    assertThat(opened.getEvaluation().getCityYes() + opened.getEvaluation().getCityNo())
        .isEqualTo(100);
  }
}
