package micropolisj.playtest.answer;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import micropolisj.engine.CensusCounter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.evaluation.CityProblem;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.map.TileView;
import micropolisj.engine.simulation.SimulationTime;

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

  static ByZone demand(Micropolis city) {
    return new ByZone(
        city.getDemand().getResValve(),
        city.getDemand().getComValve(),
        city.getDemand().getIndValve());
  }

  static List<String> problems(Micropolis city) {
    return Arrays.stream(city.getEvaluation().getProblemOrder()).map(CityProblem::name).toList();
  }

  public static EvaluationReport evaluation(Micropolis city) {
    CityEval evaluation = city.getEvaluation();
    return new EvaluationReport(
        evaluation.getCityScore(),
        evaluation.getDeltaCityScore(),
        Words.sizeClass(evaluation.getCityClass()),
        evaluation.getCityYes(),
        evaluation.getCityAssValue(),
        Arrays.stream(evaluation.getProblemOrder())
            .map(problem ->
                new ProblemVotes(
                    problem.name(), evaluation.getProblemVotes().getOrDefault(problem, 0)))
            .toList());
  }

  public static StatusReport status(Micropolis city) {
    return new StatusReport(
        date(city.getSimulation().time()),
        city.getSimulation().time().getCityTime(),
        Difficulty.forLevel(city.getSettings().getOptions().gameLevel()),
        city.getBudget().getTotalFunds(),
        city.getCityPopulation(),
        demand(city),
        city.getBudget().getCityTax(),
        city.getEvaluation().getCityScore(),
        problems(city),
        city.getCensus().get(CensusCounter.UNPOWERED_ZONE),
        city.getSettings().getOptions().autoBudget(),
        city.getSettings().getOptions().autoBulldoze(),
        !city.getSettings().getOptions().noDisasters(),
        String.format(Locale.ROOT, "%08x", hash(city.getCityMap())));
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

  public static BudgetReport budget(Micropolis city) {
    BudgetNumbers numbers = city.generateBudget();
    return new BudgetReport(
        city.getBudget().getCityTax(),
        numbers.getTaxIncome(),
        new DepartmentBudget(
            percent(city.getBudget().getRoadPercent()),
            numbers.getRoadFunded(),
            numbers.getRoadRequest()),
        new DepartmentBudget(
            percent(city.getBudget().getFirePercent()),
            numbers.getFireFunded(),
            numbers.getFireRequest()),
        new DepartmentBudget(
            percent(city.getBudget().getPolicePercent()),
            numbers.getPoliceFunded(),
            numbers.getPoliceRequest()));
  }

  private static long percent(double share) {
    return Math.round(share * PERCENT_SCALE);
  }
}
