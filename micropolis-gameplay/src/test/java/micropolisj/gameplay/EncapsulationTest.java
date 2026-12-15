package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Iterator;
import java.util.Random;
import micropolisj.foundation.map.BuildingInfo;
import micropolisj.gameplay.sprite.MonsterSprite;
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
    CityParts parts = new CityParts(new Random(1));
    parts.getSprites().add(new MonsterSprite(parts, 10, 10));
    Iterator<Sprite> sprites = parts.getSprites().view().iterator();
    sprites.next();

    assertThatThrownBy(sprites::remove).isInstanceOf(UnsupportedOperationException.class);
  }
}
