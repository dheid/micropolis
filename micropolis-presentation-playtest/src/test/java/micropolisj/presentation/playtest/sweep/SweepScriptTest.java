package micropolisj.presentation.playtest.sweep;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.GameScenarioCommand;
import micropolisj.presentation.playtest.command.LoadCommand;
import micropolisj.presentation.playtest.command.NewCommand;
import micropolisj.presentation.playtest.command.TerrainCommand;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SweepScriptTest {

  private static Stream<Arguments> foundingCommands() {
    return Stream.of(
        Arguments.of(new NewCommand(9, null), new NewCommand(2, null)),
        Arguments.of(new LoadCommand(9, "a.cty"), new LoadCommand(2, "a.cty")),
        Arguments.of(new TerrainCommand(9, "a.txt"), new TerrainCommand(2, "a.txt")),
        Arguments.of(
            new GameScenarioCommand(9, Scenario.BERN), new GameScenarioCommand(2, Scenario.BERN)));
  }

  @ParameterizedTest
  @MethodSource("foundingCommands")
  void foundsTheCityWithTheSeedOfTheRun(Command<?> written, Command<?> played) {
    assertThat(SweepScript.withSeed(written, 2)).isEqualTo(played);
  }
}
