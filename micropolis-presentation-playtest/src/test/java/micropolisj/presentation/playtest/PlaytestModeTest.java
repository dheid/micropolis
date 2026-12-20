package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY_7;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

class PlaytestModeTest {
  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void foundsClassicCities() throws CommandException {
    assertThat(run(session, NEW_CITY_7, FULL_STATUS)).contains("\"mode\":\"CLASSIC\"");
  }

  @Test
  void switchesTheCityToTheModernMode() throws CommandException {
    run(session, NEW_CITY_7, "{'command':'set','option':'MODERN_MODE','enabled':true}");

    assertThat(run(session, FULL_STATUS)).contains("\"mode\":\"MODERN\"");
  }
}
