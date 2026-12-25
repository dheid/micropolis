package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.move.ReloadMove;
import org.junit.jupiter.api.Test;

class ReplayFormReopeningTest {

  private final byte[] file = new RandomPlayer(3).play(1).getCity().getStorage().toBytes();

  @Test
  void namesTheCityThatOpeningTheFileGives() throws IOException {
    City opened = new City(new Random(1));
    opened.getStorage().open(new ByteArrayInputStream(file));

    assertThat(ReplayForm.reopening(file, 5).move())
        .isEqualTo(ReloadMove.opening(5, ReplayForm.bytesOf(opened)));
  }
}
