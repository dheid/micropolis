package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.sprite.TrainSprite;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import org.junit.jupiter.api.Test;

class TrainRideTest {

  private static CityParts cityWithDeadEndTrack() {
    CityParts parts = TownFixture.flatParts(5);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(new City(parts).getToolTarget(), 20, 30);
    rail.dragTo(40, 30);
    rail.apply();
    return parts;
  }

  /** Lets the train ride for a while and tells whether it moved at all. */
  private static boolean ride(CityParts parts, TrainSprite train, int times) {
    City city = new City(parts);
    int startX = train.getX();
    boolean moved = false;
    for (int i = 0; i < times; i++) {
      city.getSimulation().step().animate();
      train.move();
      moved |= train.getX() != startX;
    }
    return moved;
  }

  @Test
  void trainMovesOnADeadEndTrack() {
    CityParts parts = cityWithDeadEndTrack();

    assertThat(ride(parts, new TrainSprite(parts, 25, 30), 1000)).isTrue();
  }

  @Test
  void trainKeepsRidingOnADeadEndTrack() {
    CityParts parts = cityWithDeadEndTrack();
    TrainSprite train = new TrainSprite(parts, 25, 30);

    ride(parts, train, 1000);

    assertThat(train.getFrame()).isNotZero();
  }

  @Test
  void trainStaysBetweenTheEndsOfItsTrack() {
    CityParts parts = cityWithDeadEndTrack();
    TrainSprite train = new TrainSprite(parts, 25, 30);

    ride(parts, train, 1000);

    assertThat(train.getX() / 16).isBetween(20, 40);
  }

  @Test
  void trainWithoutRailsRetiresImmediately() {
    CityParts parts = TownFixture.flatParts(6);
    TrainSprite train = new TrainSprite(parts, 25, 30);

    ride(parts, train, 40);

    assertThat(train.getFrame()).isZero();
  }
}
