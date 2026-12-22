package micropolisj.presentation.client.layout;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.minimap.FakeViewport;
import org.junit.jupiter.api.Test;

/** Showing the evaluation, as a query on the city hall does. */
class WindowViewsEvaluationTest {
  private final WindowViews views =
      new WindowViews(new City(new Random(1)).getMapSource(), new FakeViewport());

  @Test
  void showsAnEvaluationThatTheFoldedPanelHid() {
    views.getSide().toggle();

    views.showEvaluation();

    assertThat(views.shown().evaluation()).isTrue();
  }

  @Test
  void leavesAShownEvaluationOpen() {
    views.showEvaluation();

    views.showEvaluation();

    assertThat(views.shown().evaluation()).isTrue();
  }
}
