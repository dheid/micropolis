package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.forecast.ForecastMeasure.CRIME;
import static micropolisj.presentation.client.forecast.ForecastMeasure.FUNDS;
import static micropolisj.presentation.client.forecast.ForecastMeasure.LAND_VALUE;
import static micropolisj.presentation.client.forecast.ForecastMeasure.POLLUTION;
import static micropolisj.presentation.client.forecast.ForecastMeasure.POPULATION;
import static micropolisj.presentation.client.forecast.ForecastMeasure.UNPOWERED_ZONES;
import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.tool.ToolResult;
import org.junit.jupiter.api.Test;

/** What the forecast card says about an outcome. */
class ForecastRowsTest {
  private static final Difference LUCK = new Difference(240, /* clear= */ false);
  private static final Averages NOTHING = new Averages(LUCK, LUCK, LUCK);

  private static List<ForecastRow> rows(Difference unpowered) {
    Averages around = new Averages(clear(5), clear(-12), new Difference(240, /* clear= */ false));
    return ForecastRows.from(
        new ForecastOutcome(ToolResult.SUCCESS, LUCK, clear(-1200), unpowered, around, NOTHING),
        Locale.US);
  }

  private static Difference clear(int median) {
    return new Difference(median, /* clear= */ true);
  }

  @Test
  void namesOnlyTheNumbersThatAllCopiesAgreeOn() {
    String unclear = STRINGS.getString("preview.unclear");

    assertThat(rows(LUCK))
        .extracting(ForecastRow::measure, ForecastRowsTest::around, row -> row.city().text())
        .containsExactly(
            tuple(LAND_VALUE, "+5", unclear),
            tuple(CRIME, "\u221212", unclear),
            tuple(POLLUTION, unclear, unclear),
            tuple(POPULATION, "", unclear),
            tuple(FUNDS, "", "\u2212$1,200"));
  }

  @Test
  void namesZonesWithoutPowerWhenTheirNumberClearlyChanges() {
    assertThat(rows(clear(2)))
        .last()
        .isEqualTo(new ForecastRow(UNPOWERED_ZONES, null, new ForecastValue("+2", Verdict.WORSE)));
  }

  @Test
  void callsLessCrimeAndMoreLandValueBetter() {
    assertThat(rows(LUCK).subList(0, 3))
        .extracting(ForecastRowsTest::verdict)
        .containsExactly(Verdict.BETTER, Verdict.BETTER, Verdict.UNCLEAR);
  }

  private static Verdict verdict(ForecastRow row) {
    ForecastValue value = row.around();
    return value == null ? Verdict.UNCLEAR : value.verdict();
  }

  private static String around(ForecastRow row) {
    ForecastValue value = row.around();
    return value == null ? "" : value.text();
  }
}
