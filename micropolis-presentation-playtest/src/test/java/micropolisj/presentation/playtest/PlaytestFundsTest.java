package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static micropolisj.presentation.playtest.PlaytestTerrainTest.TERRAIN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The funds of a city drawn on a terrain sketch can be set, those of any other city not. */
class PlaytestFundsTest {

  private static final String FUNDS = "{'command':'funds','amount':5000000}";
  private static final String REFUSAL = "only in a city founded by terrain";

  private final PlaytestSession session = new PlaytestSession(100);

  private void assertRefused(String... commands) {
    assertThatThrownBy(() -> run(session, commands))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining(REFUSAL);
  }

  @Test
  void setsTheFundsAfterTerrain() throws CommandException {
    assertThat(run(session, TERRAIN, FUNDS, FULL_STATUS)).contains("\"funds\":5000000");
  }

  @Test
  void isRefusedAfterNew() {
    assertRefused(NEW_CITY, FUNDS);
  }

  @Test
  void isRefusedAfterLoadingADrawnCity(@TempDir Path folder) {
    Path saved = folder.resolve("drawn.cty");

    assertRefused(
        TERRAIN,
        "{'command':'save','file':" + SessionRun.quoted(saved) + "}",
        "{'command':'load','seed':1,'file':" + SessionRun.quoted(saved) + "}",
        FUNDS);
  }

  @Test
  void isRefusedWithoutACity() {
    assertThatThrownBy(() -> run(session, FUNDS)).isInstanceOf(CommandException.class);
  }

  @Test
  void rejectsNegativeFunds() {
    assertThatThrownBy(() -> run(session, TERRAIN, "{'command':'funds','amount':-1}"))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("-1");
  }
}
