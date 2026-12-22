package micropolisj.presentation.client.evaluation;

import java.util.Arrays;
import java.util.Optional;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.HousingWording;

/** What helps while a housing shortage is the problem the citizens name most. */
final class HousingHint {

  private HousingHint() {}

  static Optional<String> hintFor(EvaluationView evaluation, HousingWording housing) {
    boolean isTop =
        Arrays.stream(evaluation.getProblemOrder())
            .filter(problem -> evaluation.getProblemVotes().getOrDefault(problem, 0) > 0)
            .findFirst()
            .filter(CityProblem.HOUSING::equals)
            .isPresent();
    return isTop && housing.isShortage()
        ? Optional.of(GuiStrings.STRINGS.getString("evaluation.hint.HOUSING_SHORTAGE"))
        : Optional.empty();
  }
}
