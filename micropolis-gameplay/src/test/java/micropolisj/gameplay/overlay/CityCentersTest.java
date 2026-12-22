package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The distance to the nearest of the centers, in units of two tiles (#397). */
class CityCentersTest {

  private final CityCenters centers = new CityCenters();

  @Test
  void isTheDistanceToAHallThatIsCloserThanTheCenter() {
    centers.addHall(20, 40);

    assertThat(centers.distance(13, 18, 30)).isEqualTo(5);
  }

  @Test
  void staysTheDistanceToTheCenterWhereThatIsCloser() {
    centers.addHall(100, 80);

    assertThat(centers.distance(13, 18, 7)).isEqualTo(7);
  }

  @Test
  void takesTheNearestOfManyHalls() {
    for (int hall = 40; hall > 0; hall--) {
      centers.addHall(2 * hall, 0);
    }

    assertThat(centers.distance(0, 0, 32)).isEqualTo(1);
  }

  @Test
  void forgetsTheHallsWhenCleared() {
    centers.addHall(20, 40);

    centers.clearHalls();

    assertThat(centers.distance(10, 20, 30)).isEqualTo(30);
  }
}
