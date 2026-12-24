package micropolisj.gameplay.evaluation;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.goal.CityYear;
import micropolisj.gameplay.setting.GameMode;

/**
 * Judges the goals the player chose for the city once a year and tells when one is reached. Only
 * the modern mode judges; in the classic one the goals rest and keep their progress. It draws no
 * random number.
 */
@RequiredArgsConstructor
public final class GoalJudge {

  private final CityParts parts;

  /** Judges the year that was just settled and evaluated, with the population it ended with. */
  public void judgeYear(int population) {
    if (parts.getSettings().getOptions().mode() != GameMode.MODERN) {
      return;
    }
    parts
        .getSettings()
        .getGoals()
        .judge(yearOf(population))
        .forEach(
            reached -> parts.getCityEvents().cityMessage(MicropolisMessage.GOAL_REACHED, null));
  }

  private CityYear yearOf(int population) {
    Census census = parts.getCensus();
    CityBudget budget = parts.getFinances().getBudget();
    return new CityYear(
        population,
        census.get(CensusCounter.POWERED_ZONE),
        census.get(CensusCounter.UNPOWERED_ZONE),
        budget.getCashFlow(),
        budget.getTotalFunds(),
        parts.getFinances().getLoan().getDebt());
  }
}
