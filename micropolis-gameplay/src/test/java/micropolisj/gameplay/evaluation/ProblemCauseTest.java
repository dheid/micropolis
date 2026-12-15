package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

class ProblemCauseTest {
  private static final CityServices NONE = new CityServices(0, 0, 0, 0, 0);

  private final ProblemProgress progress = new ProblemProgress();
  private final List<MicropolisMessage> praise = new ArrayList<>();

  private void year(CityProblem problem, boolean top, int severity, CityServices services) {
    praise.addAll(
        progress.judge(top ? List.of(problem) : List.of(), Map.of(problem, severity), services));
  }

  private void top(CityProblem problem) {
    year(problem, /* top= */ true, 100, NONE);
  }

  private void gone(CityProblem problem, CityServices services) {
    year(problem, /* top= */ false, 10, services);
  }

  @Test
  void namesNoCauseThatItCannotSee() {
    top(CityProblem.CRIME);
    top(CityProblem.CRIME);
    gone(CityProblem.CRIME, NONE);
    gone(CityProblem.CRIME, NONE);

    assertThat(praise).containsExactly(MicropolisMessage.CRIME_SOLVED);
  }

  @Test
  void namesMoreFireCoverage() {
    top(CityProblem.FIRE);
    top(CityProblem.FIRE);
    gone(CityProblem.FIRE, new CityServices(0, 0, 1, 1000, 0));
    gone(CityProblem.FIRE, new CityServices(0, 0, 1, 1000, 0));

    assertThat(praise).containsExactly(MicropolisMessage.FIRE_SOLVED_BY_FIRE_DEPARTMENT);
  }

  @Test
  void namesMoreRailsForTraffic() {
    top(CityProblem.TRAFFIC);
    top(CityProblem.TRAFFIC);
    gone(CityProblem.TRAFFIC, new CityServices(0, 0, 0, 0, 20));
    gone(CityProblem.TRAFFIC, new CityServices(0, 0, 0, 0, 20));

    assertThat(praise).containsExactly(MicropolisMessage.TRAFFIC_SOLVED_BY_RAIL);
  }
}
