package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

class ProblemProgressTest {
  private static final CityServices NONE = new CityServices(0, 0, 0, 0, 0, 0, 0, 0);
  private static final CityServices POLICE = new CityServices(1, 1000, 0, 0, 0, 0, 0, 0);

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
  void praisesAProblemThatStayedAwayForTwoYears() {
    top(CityProblem.CRIME);
    top(CityProblem.CRIME);
    gone(CityProblem.CRIME, POLICE);
    gone(CityProblem.CRIME, POLICE);

    assertThat(praise).containsExactly(MicropolisMessage.CRIME_SOLVED_BY_POLICE);
  }

  @Test
  void praisesOnlyOnce() {
    top(CityProblem.CRIME);
    top(CityProblem.CRIME);
    for (int i = 0; i < 10; i++) {
      gone(CityProblem.CRIME, POLICE);
    }

    assertThat(praise).hasSize(1);
  }

  @Test
  void ignoresAProblemThatHoversAroundTheThreshold() {
    for (int i = 0; i < 10; i++) {
      top(CityProblem.CRIME);
      gone(CityProblem.CRIME, NONE);
    }

    assertThat(praise).isEmpty();
  }

  @Test
  void doesNotPraiseAProblemThatOnlyGotOutranked() {
    top(CityProblem.CRIME);
    top(CityProblem.CRIME);
    year(CityProblem.CRIME, /* top= */ false, 100, NONE);
    year(CityProblem.CRIME, /* top= */ false, 100, NONE);

    assertThat(praise).isEmpty();
  }

  @Test
  void doesNotPraiseAProblemSeenOnce() {
    top(CityProblem.CRIME);
    gone(CityProblem.CRIME, POLICE);
    gone(CityProblem.CRIME, POLICE);

    assertThat(praise).isEmpty();
  }

  @Test
  void startsAgainAfterForgetting() {
    top(CityProblem.CRIME);
    top(CityProblem.CRIME);
    progress.forget();
    gone(CityProblem.CRIME, POLICE);
    gone(CityProblem.CRIME, POLICE);

    assertThat(praise).isEmpty();
  }
}
