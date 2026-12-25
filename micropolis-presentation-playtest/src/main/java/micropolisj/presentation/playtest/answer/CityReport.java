package micropolisj.presentation.playtest.answer;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.economy.LoanView;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.answer.budget.DepartmentBudget;
import micropolisj.presentation.playtest.answer.loan.LoanReport;
import org.jspecify.annotations.Nullable;

/** Describes a city in words and quantities. */
public final class CityReport {

  private static final int WEEKS_PER_MONTH = 4;
  private static final int WEEKS_PER_YEAR = 48;
  private static final int FIRST_YEAR = 1900;
  private static final int PERCENT_SCALE = 100;

  private CityReport() {}

  /** The year and month as ISO 8601 writes them. */
  static String date(SimulationTime time) {
    int week = time.getCityTime();
    return String.format(
        Locale.ROOT,
        "%d-%02d",
        FIRST_YEAR + week / WEEKS_PER_YEAR,
        week % WEEKS_PER_YEAR / WEEKS_PER_MONTH + 1);
  }

  public static ByZone demand(ReportedCity city) {
    return new ByZone(
        city.demand().getResValve(), city.demand().getComValve(), city.demand().getIndValve());
  }

  static BrakesByZone demandBrakes(ReportedCity city) {
    return new BrakesByZone(
        city.demand().getResBrake(), city.demand().getComBrake(), city.demand().getIndBrake());
  }

  static List<String> problems(ReportedCity city) {
    return Arrays.stream(city.evaluation().getProblemOrder()).map(CityProblem::name).toList();
  }

  public static EvaluationReport evaluation(ReportedCity city) {
    EvaluationView evaluation = city.evaluation();
    return new EvaluationReport(
        evaluation.getCityScore(),
        evaluation.getDeltaCityScore(),
        Words.sizeClass(evaluation.getCityClass()),
        evaluation.getCityYes(),
        evaluation.getCityAssValue(),
        Arrays.stream(evaluation.getProblemOrder())
            .map(problem ->
                new ProblemVotes(
                    problem.name(),
                    evaluation.getProblemVotes().getOrDefault(problem, 0),
                    evaluation.getProblemVoteChanges().get(problem)))
            .toList(),
        city.census().getTrips().getArrivedPercent().stream().boxed().findFirst().orElse(null),
        RunReports.reportOf(city));
  }

  public static StatusReport status(ReportedCity city) {
    return new StatusReport(
        date(city.time().get()),
        city.time().get().getCityTime(),
        Difficulty.forLevel(city.options().get().gameLevel()),
        city.budget().getTotalFunds(),
        city.population().getAsInt(),
        demand(city),
        demandBrakes(city),
        city.budget().getCityTax(),
        city.evaluation().getCityScore(),
        problems(city),
        city.census().get(CensusCounter.UNPOWERED_ZONE),
        city.power().getPowerUse(),
        city.power().getPowerCapacity(),
        city.options().get().autoBudget(),
        city.options().get().autoBulldoze(),
        !city.options().get().noDisasters(),
        city.options().get().mode(),
        String.format(Locale.ROOT, "%08x", hash(city.map())),
        city.scenario().get().orElse(null),
        RunReports.reportOf(city));
  }

  /** The hash of the tiles with their power bit, as hashing the rows of the raw map gives it. */
  private static int hash(TileView map) {
    int hash = 1;
    for (int y = 0; y < map.getHeight(); y++) {
      int row = 1;
      for (int x = 0; x < map.getWidth(); x++) {
        int power = map.isTilePowered(x, y) ? TileConstants.PWRBIT : 0;
        row = 31 * row + (map.getTile(x, y) | power);
      }
      hash = 31 * hash + row;
    }
    return hash;
  }

  public static BudgetReport budget(ReportedCity city) {
    BudgetNumbers numbers = city.forecast().get();
    return new BudgetReport(
        city.budget().getCityTax(),
        numbers.getTaxIncome(),
        new DepartmentBudget(
            percent(city.budget().getRoadPercent()),
            numbers.getRoadFunded(),
            numbers.getRoadRequest()),
        new DepartmentBudget(
            percent(city.budget().getFirePercent()),
            numbers.getFireFunded(),
            numbers.getFireRequest()),
        new DepartmentBudget(
            percent(city.budget().getPolicePercent()),
            numbers.getPoliceFunded(),
            numbers.getPoliceRequest()),
        loan(city.loan().get()));
  }

  private static @Nullable LoanReport loan(LoanView loan) {
    if (loan.getDebt() == 0 && loan.getAvailableCredit() == 0 && loan.getInterestDue() == 0) {
      return null;
    }
    return new LoanReport(loan.getDebt(), loan.getAvailableCredit(), loan.getInterestDue());
  }

  private static long percent(double share) {
    return Math.round(share * PERCENT_SCALE);
  }
}
