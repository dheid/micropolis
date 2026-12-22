package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY_7;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/**
 * The loan of the modern mode, borrowed and repaid with the commands {@code borrow}, {@code repay}.
 */
class PlaytestLoanTest {

  private static final String MODERN = "{'command':'set','option':'MODERN_MODE','enabled':true}";
  private static final String CLASSIC = "{'command':'set','option':'MODERN_MODE','enabled':false}";
  private static final String BORROW_3000 = "{'command':'borrow','amount':3000}";
  private static final String BUDGET = "{'command':'budget'}";

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void borrowsInAModernCity() throws CommandException {
    String answer = run(session, NEW_CITY_7, MODERN, BORROW_3000);

    assertThat(answer).isEqualTo("{\"amount\":3000,\"debt\":3000}");
  }

  @Test
  void refusesToBorrowInAClassicCity() {
    assertThatThrownBy(() -> run(session, NEW_CITY_7, BORROW_3000))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("MUNICIPAL_LOAN");
  }

  @Test
  void borrowsOnlyAsFarAsTheCreditReaches() throws CommandException {
    String answer = run(session, NEW_CITY_7, MODERN, "{'command':'borrow','amount':999999}");

    assertThat(answer).contains("\"debt\":10000");
  }

  @Test
  void repaysNoMoreThanTheDebt() throws CommandException {
    String answer =
        run(session, NEW_CITY_7, MODERN, BORROW_3000, "{'command':'repay','amount':5000}");

    assertThat(answer).isEqualTo("{\"amount\":3000,\"debt\":0}");
  }

  @Test
  void repaysAfterTheRuleWasSwitchedOff() throws CommandException {
    String answer =
        run(session, NEW_CITY_7, MODERN, BORROW_3000, CLASSIC, "{'command':'repay','amount':1000}");

    assertThat(answer).contains("\"amount\":1000,\"debt\":2000");
  }

  @Test
  void refusesAnAmountThatIsNotPositive() {
    assertThatThrownBy(() -> run(session, NEW_CITY_7, MODERN, "{'command':'borrow','amount':0}"))
        .isInstanceOf(CommandException.class);
  }

  @Test
  void aForecastStartsFromTheCityWithItsLoan() throws CommandException {
    String answer =
        run(
            session,
            NEW_CITY_7,
            MODERN,
            BORROW_3000,
            "{'command':'forecast','tool':'FIRE','x':2,'y':2,'steps':1}");

    assertThat(answer).contains("\"without\":{\"funds\":23000");
  }

  @Test
  void theBudgetShowsTheLoan() throws CommandException {
    String answer = run(session, NEW_CITY_7, MODERN, BORROW_3000, BUDGET);

    assertThat(answer)
        .contains("\"loan\":{\"debt\":3000,\"availableCredit\":7000,\"interestDue\":0}");
  }

  @Test
  void theBudgetOfAClassicCityHasNoLoan() throws CommandException {
    assertThat(run(session, NEW_CITY_7, BUDGET)).doesNotContain("loan");
  }

  @Test
  void theBudgetOfAModernCityShowsTheCreditBeforeAnyLoan() throws CommandException {
    assertThat(run(session, NEW_CITY_7, MODERN, BUDGET))
        .contains("\"loan\":{\"debt\":0,\"availableCredit\":10000");
  }
}
