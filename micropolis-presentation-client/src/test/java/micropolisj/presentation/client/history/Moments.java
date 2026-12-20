package micropolisj.presentation.client.history;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.checkpoint.CityCheckpoint;

/** Moments for tests, all of the same city but at different times. */
final class Moments {

  private static final CityCheckpoint CHECKPOINT =
      new City(new Random(1)).getStorage().getCheckpoints().capture();

  private Moments() {}

  static Moment year(int cityTime) {
    return new Moment(MomentKind.YEAR, cityTime, 0, CHECKPOINT);
  }

  static Moment disaster(int cityTime) {
    return new Moment(MomentKind.BEFORE_DISASTER, cityTime, 0, CHECKPOINT);
  }

  static Moment left(int cityTime) {
    return new Moment(MomentKind.LEFT, cityTime, 0, CHECKPOINT);
  }
}
