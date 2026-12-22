package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class PowerHistorySectionTest {

  private static final int LENGTH = 240;

  private static History power() {
    History history = new History();
    Arrays.setAll(history.getPower(), i -> i % 101);
    return history;
  }

  private static byte[] saved(GameMode mode, History history) {
    return CityFile.toBytes(
        ExampleCity.VALUES.withMode(mode), history, new char[HEIGHT][WIDTH], (x, y) -> false);
  }

  private static History read(byte[] file, History history) throws IOException {
    CityFile.read(new ByteArrayInputStream(file), new char[HEIGHT][WIDTH], history);
    return history;
  }

  private static byte[] withPower(byte[] content) throws IOException {
    return SectionedCity.sectioned(1, SectionedCity.section("POWR", content.length, content));
  }

  @Test
  void readsBackThePowerHistoryOfAModernCity() throws IOException {
    assertThat(read(saved(GameMode.MODERN, power()), new History()).getPower())
        .isEqualTo(power().getPower());
  }

  @Test
  void leavesTheBytesOfAClassicCityAsTheyWere() {
    assertThat(saved(GameMode.CLASSIC, power())).isEqualTo(saved(GameMode.CLASSIC, new History()));
  }

  @Test
  void writesNoSectionForAnEmptyPowerHistory() {
    assertThat(new String(saved(GameMode.MODERN, new History()), US_ASCII)).doesNotContain("POWR");
  }

  @Test
  void clearsThePowerHistoryOfAFileWithoutTheSection() throws IOException {
    assertThat(read(SectionedCity.classicBytes(), power()).getPower()).containsOnly(0);
  }

  @Test
  void rejectsASectionShorterThanTheSeries() {
    assertThatThrownBy(() -> read(withPower(new byte[100]), new History()))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("power");
  }

  @Test
  void clampsValuesAboveHundredPercent() throws IOException {
    byte[] content = new byte[LENGTH + 10];
    Arrays.fill(content, (byte) 200);

    assertThat(read(withPower(content), new History()).getPower()).containsOnly(100);
  }
}
