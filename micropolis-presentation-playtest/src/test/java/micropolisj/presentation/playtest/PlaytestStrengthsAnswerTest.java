package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** What a session answers to a query about a home with parks nearby. */
class PlaytestStrengthsAnswerTest {

  private static final String MODERN = "{'command':'set','option':'MODERN_MODE','enabled':true}";
  private static final String PARKS = "{'command':'tool','tool':'PARK','x':14,'y':";

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void namesWhatIsGoodAboutAZone() throws CommandException {
    run(session, NEW_CITY, MODERN);

    assertThat(
            run(
                session,
                "{'command':'tool','tool':'RESIDENTIAL','x':10,'y':10}",
                PARKS + "9}",
                PARKS + "10}",
                PARKS + "11}",
                PARKS + "12}",
                "{'command':'query','x':10,'y':10}"))
        .contains("\"strengths\":[\"GREEN_NEARBY\"]");
  }
}
