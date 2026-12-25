package micropolisj.presentation.client.score.weekly;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.newcity.NewMap;
import org.junit.jupiter.api.Test;

class WeeklyCitiesTest {

  private static final WeeklyMap WEEK = WeeklyMap.onDay(LocalDate.of(2026, 12, 25));
  private static final int TEN_YEARS = 10;

  @Test
  void beginsAWeeklyRunWithTheSeedAndTheLevelOfTheWeek() {
    RunState run = founded(1).getRun().getState().orElseThrow();

    assertThat(run)
        .extracting(RunState::id, RunState::start, RunState::seed, RunState::level, RunState::mode)
        .containsExactly(8L, RunStart.WEEKLY, WEEK.seed(), WEEK.level(), GameMode.MODERN);
  }

  @Test
  void foundsTheCityWithoutDisasters() {
    assertThat(founded(1).getSettings().getOptions().noDisasters()).isTrue();
  }

  @Test
  void namesTheCity() {
    List<String> names = new ArrayList<>();

    new WeeklyCities(() -> new City(new Random(1)), (city, name) -> names.add(name), () -> 8L)
        .map(WEEK)
        .play()
        .accept(WEEK.level());

    assertThat(names).singleElement().asString().isNotBlank();
  }

  @Test
  void givesTheSameCityAfterTenYearsWithoutAPlayer() {
    City first = afterTenYears(founded(1));
    City second = afterTenYears(founded(2));

    assertThat(ReplayForm.sha256Of(first)).isEqualTo(ReplayForm.sha256Of(second));
  }

  @Test
  void playsTheCityOfThePreview() {
    List<City> played = new ArrayList<>();
    NewMap preview =
        new WeeklyCities(() -> new City(new Random(1)), (city, name) -> played.add(city), () -> 8L)
            .map(WEEK);

    preview.play().accept(WEEK.level());

    assertThat(played).extracting(City::getMapSource).containsExactly(preview.map());
  }

  @Test
  void playsAtTheDifficultyOfTheWeekWhateverIsAskedFor() {
    List<City> played = new ArrayList<>();
    new WeeklyCities(() -> new City(new Random(1)), (city, name) -> played.add(city), () -> 8L)
        .map(WEEK)
        .play()
        .accept((WEEK.level() + 1) % 3);

    assertThat(played)
        .extracting(city -> city.getSettings().getOptions().gameLevel())
        .containsExactly(WEEK.level());
  }

  private static City founded(long chance) {
    City[] played = new City[1];
    new WeeklyCities(() -> new City(new Random(chance)), (city, name) -> played[0] = city, () -> 8L)
        .map(WEEK)
        .play()
        .accept(WEEK.level());
    return checkNotNull(played[0]);
  }

  private static City afterTenYears(City city) {
    while (city.getRun().getState().orElseThrow().years().size() < TEN_YEARS) {
      city.getSimulation().step().animate();
    }
    return city;
  }
}
