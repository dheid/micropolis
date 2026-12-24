package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.google.common.primitives.ImmutableIntArray;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.persistence.CityFileFormatException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CheckpointCodecTest {

  static CityCheckpoint busyCheckpoint() {
    City city = BusyCities.town();
    TownFixture.tick(city, 1237);
    BusyCities.strike(city);
    TownFixture.tick(city, 30);
    return city.getStorage().getCheckpoints().capture();
  }

  static byte[] bytes(CityCheckpoint checkpoint) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    CheckpointCodec.write(checkpoint, new DataOutputStream(bytes));
    return bytes.toByteArray();
  }

  static CityCheckpoint read(byte[] bytes) throws IOException {
    return CheckpointCodec.read(new DataInputStream(new ByteArrayInputStream(bytes)));
  }

  private static CityCheckpoint withState(CityCheckpoint checkpoint, ImmutableIntArray state) {
    return new CityCheckpoint(
        checkpoint.randomSeed(), checkpoint.values(), checkpoint.layout(), state);
  }

  @Test
  void aReadCheckpointGoesOnLikeTheWrittenOne() throws IOException {
    CityCheckpoint written = busyCheckpoint();
    City original = new City(new Random(2));
    City restored = new City(new Random(3));
    original.getStorage().getCheckpoints().restore(written);
    restored.getStorage().getCheckpoints().restore(read(bytes(written)));

    TownFixture.tick(original, 3000);
    TownFixture.tick(restored, 3000);

    assertThat(restored.getStorage().getCheckpoints().capture())
        .isEqualTo(original.getStorage().getCheckpoints().capture());
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 7, 12, 200, 1000})
  void rejectsACutOffCheckpoint(int length) throws IOException {
    byte[] cut = Arrays.copyOf(bytes(busyCheckpoint()), length);

    assertThatExceptionOfType(IOException.class).isThrownBy(() -> read(cut));
  }

  @Test
  void rejectsAStateThatEndsTooEarly() throws IOException {
    CityCheckpoint checkpoint = busyCheckpoint();
    byte[] damaged = bytes(withState(checkpoint, checkpoint.state().subArray(0, 100)));

    assertThatExceptionOfType(CityFileFormatException.class).isThrownBy(() -> read(damaged));
  }

  @ParameterizedTest
  @ValueSource(ints = {Integer.MIN_VALUE, -1, Integer.MAX_VALUE})
  void rejectsALengthThatNoCheckpointHas(int length) throws IOException {
    byte[] damaged = bytes(busyCheckpoint());
    // the length of the values follows the layout and the seed
    ByteBuffer.wrap(damaged).putInt(Integer.BYTES + Long.BYTES, length);

    assertThatExceptionOfType(CityFileFormatException.class).isThrownBy(() -> read(damaged));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 29, Integer.MAX_VALUE})
  void rejectsALayoutThatThisGameDoesNotKnow(int layout) throws IOException {
    byte[] damaged = bytes(busyCheckpoint());
    ByteBuffer.wrap(damaged).putInt(0, layout);

    assertThatExceptionOfType(CityFileFormatException.class).isThrownBy(() -> read(damaged));
  }
}
