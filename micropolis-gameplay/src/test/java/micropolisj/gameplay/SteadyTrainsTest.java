package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.sprite.TrainSprite;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import org.junit.jupiter.api.Test;

/** With the rule of steady courses a train does not keep turning left at the junctions. */
class SteadyTrainsTest {
  private static final int TRAIN_NORTH = 0;
  private static final int TRAIN_EAST = 1;
  private static final int TRAIN_SOUTH = 2;
  private static final int TRAINS = 400;

  /** The trains that left a crossing, which they reached from the west, in the direction. */
  private static long trainsLeaving(int direction) {
    return IntStream.range(0, TRAINS).filter(seed -> crossed(seed) == direction).count();
  }

  private static int crossed(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.STEADY_COURSES, /* on= */ true);
    rail(parts, 20, 30, 60, 30);
    rail(parts, 40, 10, 40, 50);
    TrainSprite train = new TrainSprite(parts, 36, 30);
    train.setDir(TRAIN_EAST);
    for (int i = 0; i < 40; i++) {
      parts.getClock().animate();
      train.move();
    }
    return train.getDir();
  }

  private static void rail(CityParts parts, int fromX, int fromY, int toX, int toY) {
    ToolStroke rail =
        MicropolisTool.RAIL.beginStroke(new City(parts).getToolTarget(), fromX, fromY);
    rail.dragTo(toX, toY);
    rail.apply();
  }

  @Test
  void aTrainTurnsLeftNoMoreOftenThanRight() {
    assertThat(trainsLeaving(TRAIN_NORTH) - trainsLeaving(TRAIN_SOUTH)).isBetween(-60L, 60L);
  }

  @Test
  void aTrainMostlyGoesStraightOn() {
    assertThat(trainsLeaving(TRAIN_EAST)).isGreaterThan(TRAINS * 2 / 5);
  }
}
