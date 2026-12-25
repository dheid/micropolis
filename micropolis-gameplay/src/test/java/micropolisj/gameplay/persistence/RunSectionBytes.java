package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.jspecify.annotations.Nullable;

/** Sections of a run made byte by byte, as the document describes them. */
final class RunSectionBytes {

  /** The version, id, start, seed, week, level, mode, rules, aids and the number of years. */
  static final int HEAD_LENGTH = 56;

  private static final int YEAR_LENGTH = 2 * Integer.BYTES;

  /** A section of a run with no rules and no aids that holds the given years. */
  static byte[] run(
      int version, int start, int startWeek, int level, int mode, int count, int years) {
    ByteBuffer content = ByteBuffer.allocate(HEAD_LENGTH + years * YEAR_LENGTH);
    content.putInt(version).putLong(1).putInt(start).putLong(5).putInt(startWeek).putInt(level);
    content.putInt(mode).putLong(0).putLong(0).putInt(count);
    for (int i = 0; i < years; i++) {
      content.putInt(100).putInt(500);
    }
    return content.array();
  }

  static byte[] plain() {
    return run(1, 0, 0, 0, 0, 0, 0);
  }

  static @Nullable RunState read(Path dir, byte[] content) throws IOException {
    byte[] file = sectioned(1, section("RUNS", content.length, content));
    Path path = Files.write(dir.resolve("city.cty"), file);
    return CityFile.read(path, new char[HEIGHT][WIDTH], new History()).run();
  }

  static RunState plainRun(int startWeek, int level, List<RunYear> years) {
    return new RunState(
        1, RunStart.NEW_MAP, 5, startWeek, level, GameMode.CLASSIC, Set.of(), years);
  }

  private RunSectionBytes() {}
}
