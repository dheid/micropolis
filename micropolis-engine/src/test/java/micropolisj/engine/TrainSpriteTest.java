package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolStroke;
import org.junit.jupiter.api.Test;

/** Characterization tests for the commuter train. */
class TrainSpriteTest {

  private static final int EAST = 1;
  private static final int WEST = 3;
  private static final int NOT_MOVING = 4;
  private static final int TRACK_Y = 30;

  private static Micropolis cityWithTrack(long seed) {
    Micropolis city = TestTown.flatCity(seed);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(city, 20, TRACK_Y);
    rail.dragTo(60, TRACK_Y);
    rail.apply();
    return city;
  }

  @Test
  void trainStartsInTheGrooveOfItsTile() {
    Micropolis city = cityWithTrack(1);

    TrainSprite train = new TrainSprite(city, 25, TRACK_Y);

    assertThat(train.getX()).isEqualTo(25 * 16 + 8);
  }

  @Test
  void trainStartsStationary() {
    Micropolis city = cityWithTrack(2);

    TrainSprite train = new TrainSprite(city, 25, TRACK_Y);

    assertThat(train.getDir()).isEqualTo(NOT_MOVING);
  }

  @Test
  void trainOnTrackSetsOffAlongIt() {
    Micropolis city = cityWithTrack(3);
    TrainSprite train = new TrainSprite(city, 25, TRACK_Y);

    train.move();

    assertThat(train.getDir()).isIn(EAST, WEST);
  }

  @Test
  void trainOnTrackShowsTheHorizontalFrame() {
    Micropolis city = cityWithTrack(4);
    TrainSprite train = new TrainSprite(city, 25, TRACK_Y);

    train.move();

    assertThat(train.getFrame()).isEqualTo(2);
  }

  @Test
  void trainWithoutTrackRetiresImmediately() {
    Micropolis city = TestTown.flatCity(5);
    TrainSprite train = new TrainSprite(city, 25, TRACK_Y);

    train.move();

    assertThat(train.getFrame()).isZero();
  }

  @Test
  void trainKeepsMovingAlongALongTrack() {
    Micropolis city = cityWithTrack(6);
    TrainSprite train = new TrainSprite(city, 40, TRACK_Y);

    for (int i = 0; i < 20; i++) {
      train.move();
    }

    assertThat(train.getFrame()).isNotZero();
  }
}
