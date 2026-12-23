package micropolisj.presentation.client.tutorial.lesson;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.Recovery;
import org.junit.jupiter.api.Test;

/** The first lesson, played in its city, and what its texts claim about the rules. */
class GettingStartedPlayTest {
  private final LessonPlayer player = new LessonPlayer();

  private City city() {
    return player.getTown().getCity();
  }

  @Test
  void completesEveryStepByWhatItAsksFor() {
    assertThat(player.playThrough()).isEmpty();
  }

  @Test
  void growsTheCityToAHundredPeople() {
    player.playThrough();

    assertThat(city().getPopulation().getAsInt()).isGreaterThanOrEqualTo(100);
  }

  @Test
  void stepsThroughTheMapThePowerTheZonesAndTheReports() {
    assertThat(GettingStartedLesson.LESSON.steps())
        .extracting(LessonStep::key)
        .containsExactly(
            Stream.of(
                    "move",
                    "zoom",
                    "plant",
                    "homes",
                    "power",
                    "road",
                    "shops",
                    "industry",
                    "grow",
                    "query",
                    "budget",
                    "evaluation")
                .map(name -> "tutorial.getting_started." + name)
                .toArray(String[]::new));
  }

  @Test
  void marksTheToolOfEveryStepThatBuilds() {
    assertThat(GettingStartedLesson.LESSON.steps())
        .extracting(LessonStep::tool)
        .containsExactly(
            null,
            null,
            MicropolisTool.POWERPLANT,
            MicropolisTool.RESIDENTIAL,
            MicropolisTool.WIRE,
            MicropolisTool.ROADS,
            MicropolisTool.COMMERCIAL,
            MicropolisTool.INDUSTRIAL,
            null,
            MicropolisTool.QUERY,
            null,
            null);
  }

  @Test
  void namesOnlyTextsThatExist() {
    Stream<String> steps =
        GettingStartedLesson.LESSON.steps().stream()
            .flatMap(step ->
                Stream.concat(
                    Stream.of(step.titleKey(), step.textKey()),
                    step.recoveries().stream().map(Recovery::textKey)));
    List<String> keys =
        Stream.concat(Stream.of(GettingStartedLesson.LESSON.titleKey()), steps).toList();

    assertThat(keys).allMatch(STRINGS::containsKey);
  }

  @Test
  void powersTheHomesAtOnceAlsoInAPausedGame() {
    player.playUpTo("power");
    city().getSettings().setSpeed(Speed.PAUSED);

    player.play("power");

    assertThat(player.getTown().shown().completed()).isTrue();
  }

  @Test
  void passesPowerOnToShopsThatTouchTheHomes() {
    player.playUpTo("shops");

    player.play("shops");

    assertThat(city().getCityMap().isTilePowered(LessonPlayer.SHOPS_COLUMN, LessonPlayer.ROW))
        .isTrue();
  }

  @Test
  void neverGrowsHomesWithoutARoad() {
    player.playUpTo("road");

    player.getTown().run(100 * 32);

    assertThat(city().getPopulation().getAsInt()).isZero();
  }
}
