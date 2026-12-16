package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;
import org.junit.jupiter.api.Test;

class StreamStorageTest {

  @Test
  void savesTheBytesOfTheCityToAStream() throws IOException {
    City town = TownFixture.town(3);
    ByteArrayOutputStream out = new ByteArrayOutputStream();

    town.getStorage().save(out);

    assertThat(out.toByteArray()).isEqualTo(town.getStorage().toBytes());
  }

  @Test
  void opensWhatItSavedToAStream() throws IOException {
    City town = TownFixture.town(3);
    byte[] saved = town.getStorage().toBytes();
    City loaded = new City(new Random(1));

    loaded.getStorage().open(new ByteArrayInputStream(saved));

    assertThat(loaded.getStorage().toBytes()).isEqualTo(saved);
  }
}
