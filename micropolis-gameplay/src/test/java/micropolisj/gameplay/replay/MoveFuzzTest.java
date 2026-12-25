package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.util.stream.Stream;
import micropolisj.gameplay.persistence.CityFileFormatException;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Moves come from strangers: whatever the bytes are, reading them either gives a run that can be
 * written again or fails with the one exception. Runs the seeds as regression tests; set {@code
 * JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class MoveFuzzTest {

  static Stream<Arguments> writtenRuns() throws IOException {
    byte[] every = MoveCodec.encode(CodecRuns.newMap(CodecRuns.everyMove()));
    byte[] scenario = MoveCodec.encode(CodecRuns.scenario());
    byte[] played = MoveCodec.encode(new SavedRun(1, new RandomPlayer(3).play(1).record()));
    return Stream.of(every, scenario, played).map(bytes -> Arguments.of((Object) bytes));
  }

  @MethodSource("writtenRuns")
  @FuzzTest(maxDuration = "1m")
  void readsOrRefusesAnyBytes(byte[] content) throws CityFileFormatException {
    SavedRun read;
    try {
      read = MoveCodec.decode(content);
    } catch (CityFileFormatException refused) {
      return;
    }
    assertThat(MoveCodec.decode(MoveCodec.encode(read))).isEqualTo(read);
  }
}
