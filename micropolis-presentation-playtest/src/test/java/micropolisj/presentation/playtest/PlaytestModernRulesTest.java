package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY_7;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** The rules of the modern mode, switched all at once; only the loan shows whether they are on. */
class PlaytestModernRulesTest {
  private static final String MODERN = "{'command':'set','option':'MODERN_MODE','enabled':true}";
  private static final String RULES_ON = "{'command':'set','option':'MODERN_RULES','enabled':true}";
  private static final String RULES_OFF =
      "{'command':'set','option':'MODERN_RULES','enabled':false}";
  private static final String BORROW = "{'command':'borrow','amount':3000}";

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void switchesEveryRuleOff() {
    assertThatThrownBy(() -> run(session, NEW_CITY_7, MODERN, RULES_OFF, BORROW))
        .hasMessageContaining("MUNICIPAL_LOAN is off");
  }

  @Test
  void keepsTheModernModeWithoutRules() throws CommandException {
    run(session, NEW_CITY_7, MODERN, RULES_OFF);

    assertThat(run(session, FULL_STATUS)).contains("\"mode\":\"MODERN\"");
  }

  @Test
  void switchesEveryRuleOnAgain() throws CommandException {
    String answer = run(session, NEW_CITY_7, MODERN, RULES_OFF, RULES_ON, BORROW);

    assertThat(answer).contains("\"amount\":3000");
  }

  @Test
  void refusesRulesInAClassicCity() {
    assertThatThrownBy(() -> run(session, NEW_CITY_7, RULES_ON))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("set MODERN_MODE first");
  }

  @Test
  void acceptsSwitchingTheRulesOffInAClassicCity() throws CommandException {
    assertThat(run(session, NEW_CITY_7, RULES_OFF)).contains("\"enabled\":false");
  }
}
