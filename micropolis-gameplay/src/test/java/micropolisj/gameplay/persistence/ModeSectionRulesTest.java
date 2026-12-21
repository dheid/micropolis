package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The rules of the modern mode in the mode section of a city file. */
class ModeSectionRulesTest {

  @TempDir private Path dir;

  private CityRecord read(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("city.cty"), content);
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History());
  }

  private static byte[] modernSection(long rules) throws IOException {
    ByteBuffer content = ByteBuffer.allocate(Integer.BYTES + Long.BYTES);
    content.putInt(GameMode.MODERN.getCode()).putLong(rules);
    return section("MODE", content.capacity(), content.array());
  }

  @Test
  void readsBackTheRulesItWrites() throws IOException {
    CityRecord modern =
        ExampleCity.VALUES
            .withMode(GameMode.MODERN)
            .withRules(Set.of(CityRule.DECAYING_POWER_CROSSINGS));
    byte[] saved =
        CityFile.toBytes(modern, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);

    assertThat(read(saved)).isEqualTo(modern);
  }

  @Test
  void setsTheBitOfARuleThatIsOn() throws IOException {
    assertThat(read(sectioned(1, modernSection(1L))).rules())
        .containsExactly(CityRule.DECAYING_POWER_CROSSINGS);
  }

  @Test
  void setsBitEightForRailsCountingAsRoads() throws IOException {
    assertThat(read(sectioned(1, modernSection(1L << 8))).rules())
        .containsExactly(CityRule.RAILS_COUNT_AS_ROADS);
  }

  @Test
  void dropsTheBitsOfUnknownRules() throws IOException {
    assertThat(read(sectioned(1, modernSection(Long.MIN_VALUE))).rules()).isEmpty();
  }

  @Test
  void readsAFileWithoutAModeSectionWithEveryRuleOff() throws IOException {
    assertThat(read(sectioned(1, new byte[0])).rules()).isEmpty();
  }

  @Test
  void readsBackTheEmptyRulesOfAClassicCity() throws IOException {
    byte[] saved =
        CityFile.toBytes(
            ExampleCity.VALUES, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);

    assertThat(read(saved).rules()).isEmpty();
  }

  @Test
  void readsASectionWithoutRulesAsNoneOn() throws IOException {
    byte[] code = ByteBuffer.allocate(Integer.BYTES).putInt(GameMode.MODERN.getCode()).array();

    assertThat(read(sectioned(1, section("MODE", code.length, code))).rules()).isEmpty();
  }
}
