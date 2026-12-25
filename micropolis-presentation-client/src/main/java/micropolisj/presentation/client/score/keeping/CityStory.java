package micropolisj.presentation.client.score.keeping;

import java.util.Arrays;
import java.util.Set;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.statistics.Chronicle;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.presentation.client.score.RunFacts;

/** The parts of a city that tell what it is like when a result is reached. */
record CityStory(
    EvaluationView evaluation, Chronicle chronicle, CityBudget budget, CitySettings settings) {

  private static final Set<ChronicleEvent> DISASTERS =
      Set.of(
          ChronicleEvent.TORNADO,
          ChronicleEvent.EARTHQUAKE,
          ChronicleEvent.FLOOD,
          ChronicleEvent.MONSTER,
          ChronicleEvent.MELTDOWN,
          ChronicleEvent.FIRE);

  /** The facts of the city as it is now, for the given state of its run. */
  RunFacts factsOf(RunState run) {
    long disasters =
        chronicle.getEntries().stream()
            .filter(entry -> DISASTERS.contains(entry.event()))
            .filter(entry -> entry.cityTime() >= run.startWeek())
            .count();
    return new RunFacts(
        evaluation.getCityPop(),
        evaluation.getCityScore(),
        evaluation.getCityYes(),
        budget.getTotalFunds(),
        budget.getLoan().getDebt(),
        budget.getCityTax(),
        Math.toIntExact(disasters),
        !settings.getOptions().noDisasters(),
        Arrays.stream(evaluation.getProblemOrder()).findFirst().map(CityProblem::name).orElse(null),
        run.aids(),
        BuildInfo.current().version());
  }
}
