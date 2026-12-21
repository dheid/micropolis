package micropolisj.presentation.client.title;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

/** The path of the view over the title city. */
class TitleTourTest {
  private static final TitleTour SQUARE =
      new TitleTour(
          List.of(
              new TourPoint(0, 0),
              new TourPoint(10, 0),
              new TourPoint(10, 10),
              new TourPoint(0, 10)));

  @Test
  void movesHalfATilePerSecond() {
    double distance = distance(SQUARE.positionAfter(0), SQUARE.positionAfter(1000));

    assertThat(distance).isCloseTo(TitleTour.TILES_PER_SECOND, within(1e-9));
  }

  @Test
  void returnsToItsStartAfterOneRound() {
    assertThat(SQUARE.positionAfter(SQUARE.roundMillis())).isEqualTo(SQUARE.positionAfter(0));
  }

  @Test
  void takesAsLongForOneRoundAsTheLengthOfThePathNeeds() {
    assertThat(SQUARE.roundMillis()).isEqualTo(80_000);
  }

  @Test
  void turnsAtTheCorners() {
    assertThat(SQUARE.positionAfter(20_000)).isEqualTo(new TourPoint(10, 0));
  }

  @Test
  void followsTheSecondSideAfterTheFirstCorner() {
    assertThat(SQUARE.positionAfter(30_000)).isEqualTo(new TourPoint(10, 5));
  }

  @Test
  void repeatsItsRounds() {
    assertThat(SQUARE.positionAfter(SQUARE.roundMillis() + 30_000))
        .isEqualTo(SQUARE.positionAfter(30_000));
  }

  @Test
  void drawsItsRoundAroundTheMiddleOfTheMap() {
    assertThat(TitleTour.over(120, 100).positionAfter(0)).isEqualTo(new TourPoint(48, 40));
  }

  @Test
  void needsAtLeastTwoPoints() {
    assertThatThrownBy(() -> new TitleTour(List.of(new TourPoint(1, 1))))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static double distance(TourPoint first, TourPoint second) {
    return Math.hypot(first.x() - second.x(), first.y() - second.y());
  }

  private static Offset<Double> within(double tolerance) {
    return Offset.offset(tolerance);
  }
}
