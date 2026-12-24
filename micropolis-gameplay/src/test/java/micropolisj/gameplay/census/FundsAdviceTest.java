package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The warning that the yearly loss will use up the funds within a year (#1291). */
class FundsAdviceTest {

  private static final int FUNDS_WEEK = 52;

  private final MessageRecorder recorder = new MessageRecorder();

  private void advise(GameMode mode, int funds, int cashFlow) {
    CityBudget budget = new CityBudget();
    budget.setTotalFunds(funds);
    budget.restore(new TaxYear(0, 0, 0, 0, cashFlow, 7, 32, 1000, 1000));
    CityEvents events = new CityEvents();
    events.subscribe(recorder);
    Advisor advisor =
        new Advisor(
            new CityReadings(new Census(), new PowerTally(), new History(), new CountGrid(0, 0)),
            new Demand(),
            budget,
            events,
            rule -> false,
            () -> mode);
    advisor.advise(new CityCondition(FUNDS_WEEK, 0, 0, 0, 0));
  }

  @Test
  void warnsWhenTheLossOfAYearExceedsTheFunds() {
    advise(GameMode.MODERN, 800, -1000);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.FUNDS_RUNNING_LOW);
  }

  @ParameterizedTest
  @CsvSource({"1500, -1000", "1000, -1000", "0, -1000", "800, 0", "800, 1000"})
  void saysNothingWhileTheFundsDoNotRunOutWithinAYear(int funds, int cashFlow) {
    advise(GameMode.MODERN, funds, cashFlow);

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void saysNothingInTheClassicMode() {
    advise(GameMode.CLASSIC, 800, -1000);

    assertThat(recorder.getMessages()).isEmpty();
  }
}
