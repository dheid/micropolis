package micropolisj.presentation.playtest.answer;

import static micropolisj.presentation.playtest.answer.ReportedCities.reported;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class CityRunReportTest {

  @Test
  void givesTheYearsAndThePointsOfTheLastClosedYear() {
    City city = new City(new Random(1));
    city.getRun().begin(run(List.of(new RunYear(1000, 500), new RunYear(2000, 800)), Set.of()));

    assertThat(CityReport.status(reported(city)).run())
        .isEqualTo(new RunReport(2, 1600, List.of()));
  }

  @Test
  void leavesOutTheRunOfACityWithoutOne() {
    City city = new City(new Random(1));

    assertThat(CityReport.status(reported(city)).run()).isNull();
  }

  @Test
  void givesNoPointsBeforeTheFirstClosedYear() {
    City city = new City(new Random(1));
    city.getRun().begin(run(List.of(), Set.of()));

    assertThat(CityReport.evaluation(reported(city)).run())
        .isEqualTo(new RunReport(0, 0, List.of()));
  }

  @Test
  void namesTheAidsOfTheRunByTheirNames() {
    City city = new City(new Random(1));
    city.getRun().begin(run(List.of(), Set.of(RunAid.EASIER_LEVEL)));

    assertThat(CityReport.evaluation(reported(city)).run())
        .extracting(RunReport::aids)
        .isEqualTo(List.of("EASIER_LEVEL"));
  }

  private static RunState run(List<RunYear> years, Set<RunAid> aids) {
    return new RunState(1, RunStart.NEW_MAP, 5, 0, 0, GameMode.CLASSIC, Set.of(), years, aids, 0);
  }
}
