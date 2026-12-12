package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Iterator;
import java.util.Random;
import micropolisj.engine.map.BuildingInfo;
import org.junit.jupiter.api.Test;

class EncapsulationTest {

  @Test
  void buildingFootprintIgnoresChangesToTheSourceArray() {
    short[] members = {1, 2};
    BuildingInfo info = new BuildingInfo(2, 1, members);

    members[0] = 9;

    assertThat(info.members()).containsExactly(1, 2);
  }

  @Test
  void buildingFootprintCannotBeChangedThroughItsAccessor() {
    BuildingInfo info = new BuildingInfo(2, 1, (short) 1, (short) 2);

    info.members()[0] = 9;

    assertThat(info.members()).containsExactly(1, 2);
  }

  @Test
  void spritesCannotBeRemovedFromOutside() {
    Micropolis city = new Micropolis(new Random(1));
    city.addSprite(new MonsterSprite(city, 10, 10));
    Iterator<Sprite> sprites = city.getSprites().iterator();
    sprites.next();

    assertThatThrownBy(sprites::remove).isInstanceOf(UnsupportedOperationException.class);
  }
}
