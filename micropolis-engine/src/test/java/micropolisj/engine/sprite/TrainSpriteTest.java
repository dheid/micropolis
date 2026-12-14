package micropolisj.engine.sprite;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.CityParts;
import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolStroke;
import org.junit.jupiter.api.Test;

/** Characterization tests for the commuter train. */
class TrainSpriteTest {

  private static final int EAST = 1;
  private static final int WEST = 3;
  private static final int NOT_MOVING = 4;
  private static final int TRACK_Y = 30;

  private static CityParts cityWithTrack(long seed) {
    CityParts parts = TestTown.flatParts(seed);
    Micropolis city = new Micropolis(parts);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(city.getToolTarget(), 20, TRACK_Y);
    rail.dragTo(60, TRACK_Y);
    rail.apply();
    return parts;
  }

  @Test
  void trainStartsInTheGrooveOfItsTile() {
    CityParts parts = cityWithTrack(1);

    TrainSprite train = new TrainSprite(parts, 25, TRACK_Y);

    assertThat(train.getX()).isEqualTo(25 * 16 + 8);
  }

  @Test
  void trainStartsStationary() {
    CityParts parts = cityWithTrack(2);

    TrainSprite train = new TrainSprite(parts, 25, TRACK_Y);

    assertThat(train.getDir()).isEqualTo(NOT_MOVING);
  }

  @Test
  void trainOnTrackSetsOffAlongIt() {
    CityParts parts = cityWithTrack(3);
    TrainSprite train = new TrainSprite(parts, 25, TRACK_Y);

    train.move();

    assertThat(train.getDir()).isIn(EAST, WEST);
  }

  @Test
  void trainOnTrackShowsTheHorizontalFrame() {
    CityParts parts = cityWithTrack(4);
    TrainSprite train = new TrainSprite(parts, 25, TRACK_Y);

    train.move();

    assertThat(train.getFrame()).isEqualTo(2);
  }

  @Test
  void trainWithoutTrackRetiresImmediately() {
    CityParts parts = TestTown.flatParts(5);
    TrainSprite train = new TrainSprite(parts, 25, TRACK_Y);

    train.move();

    assertThat(train.getFrame()).isZero();
  }

  @Test
  void trainKeepsMovingAlongALongTrack() {
    CityParts parts = cityWithTrack(6);
    TrainSprite train = new TrainSprite(parts, 40, TRACK_Y);

    for (int i = 0; i < 20; i++) {
      train.move();
    }

    assertThat(train.getFrame()).isNotZero();
  }

  @Test
  void trainAtTheLeftBorderFindsNoTrackBeyondIt() {
    CityParts parts = TestTown.flatParts(7);
    MicropolisTool.RAIL.beginStroke(new Micropolis(parts).getToolTarget(), 0, TRACK_Y).apply();
    TrainSprite train = new TrainSprite(parts, 0, TRACK_Y);

    train.move();

    assertThat(train.getFrame()).isZero();
  }

  @Test
  void trainAtTheTopBorderFindsNoTrackBeyondIt() {
    CityParts parts = TestTown.flatParts(8);
    MicropolisTool.RAIL.beginStroke(new Micropolis(parts).getToolTarget(), 25, 0).apply();
    TrainSprite train = new TrainSprite(parts, 25, 0);

    train.move();

    assertThat(train.getFrame()).isZero();
  }
}
