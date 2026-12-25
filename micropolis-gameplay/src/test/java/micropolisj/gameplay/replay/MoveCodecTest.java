package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.run.RunStart;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MoveCodecTest {

  private static SavedRun roundTrip(SavedRun saved) throws CityFileFormatException {
    return MoveCodec.decode(MoveCodec.encode(saved));
  }

  @Test
  void keepsEveryKindOfMoveAndEveryValueOfOne() throws CityFileFormatException {
    SavedRun saved = CodecRuns.newMap(CodecRuns.everyMove());

    assertThat(roundTrip(saved)).isEqualTo(saved);
  }

  @Test
  void keepsTheScenarioAndTheNumberOfTheSimulation() throws CityFileFormatException {
    assertThat(roundTrip(CodecRuns.scenario())).isEqualTo(CodecRuns.scenario());
  }

  @ParameterizedTest
  @EnumSource(value = RunStart.class, mode = EnumSource.Mode.EXCLUDE, names = "SCENARIO")
  void keepsHowTheRunStarted(RunStart start) throws CityFileFormatException {
    SavedRun saved = new SavedRun(1, CodecRuns.run(start, /* scenario= */ null, List.of()));

    assertThat(roundTrip(saved)).isEqualTo(saved);
  }
}
