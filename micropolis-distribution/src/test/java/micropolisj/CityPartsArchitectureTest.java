package micropolisj;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchRule;
import java.util.Set;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

/** Who reads a city takes the parts it reads, not the city. */
class CityPartsArchitectureTest {

  /**
   * The classes that found, load, switch or paint whole cities, and the only ones that know the
   * composition root {@link City}; they hand its parts to everything else.
   */
  private static final Set<String> COMPOSITION =
      Set.of(
          "micropolisj.Micropolis",
          "micropolisj.gameplay.City",
          // loads a city that it throws away, to reject a damaged checkpoint
          "micropolisj.gameplay.checkpoint.CheckpointCodec",
          "micropolisj.presentation.client.persistence.CityFiles",
          "micropolisj.presentation.client.persistence.CityHost",
          "micropolisj.presentation.client.loop.PlayedCity",
          // keep, show and restore the timeline of whichever city is played
          "micropolisj.presentation.client.history.PlayedHistory",
          "micropolisj.presentation.client.history.MomentPreview",
          // bulldozes in a copy of the played city to count the zones that lose their power
          "micropolisj.presentation.client.tool.DemolitionCheck",
          "micropolisj.presentation.client.history.TimeTravelRestore",
          // founds copies of the played city for a forecast
          "micropolisj.presentation.client.forecast.CityCopy",
          "micropolisj.presentation.window.CityViews",
          "micropolisj.presentation.window.MainWindow",
          "micropolisj.presentation.client.game.NewCityChoice",
          "micropolisj.presentation.window.NewCityDialog",
          "micropolisj.presentation.client.newcity.GeneratedMaps",
          // creates each new city in the mode of new cities
          "micropolisj.presentation.client.newcity.NewCities",
          "micropolisj.presentation.client.newcity.RecentCityPreview",
          // founds the city of the first lesson of the tutorial
          "micropolisj.presentation.client.tutorial.lesson.GettingStartedCity",
          // loads the city of a further lesson and lets it settle
          "micropolisj.presentation.client.tutorial.lesson.LessonCityFile",
          // the lessons there are, and starting one in a new city of its own
          "micropolisj.presentation.client.tutorial.PreparedLesson",
          "micropolisj.presentation.client.tutorial.TutorialCities",
          "micropolisj.presentation.client.sample.SampleCity",
          // reads the sample city behind the welcome dialog and hands out its map only
          "micropolisj.presentation.client.title.TitleCity",
          "micropolisj.presentation.client.scenario.ShippedScenario",
          "micropolisj.presentation.client.persistence.CityReader",
          // found a city again and make the moves of its player
          "micropolisj.gameplay.replay.MoveEffects",
          "micropolisj.gameplay.replay.ReplayForm",
          "micropolisj.gameplay.replay.ReplayedCity",
          "micropolisj.gameplay.replay.RunFoundings",
          "micropolisj.gameplay.replay.RunReplayer",
          "micropolisj.presentation.client.persistence.SampleCities",
          "micropolisj.presentation.client.persistence.ScenarioCities",
          // founds the city of a challenge
          "micropolisj.presentation.client.score.accepting.ChallengeCities",
          // hand the founding of fixed maps from the window on
          "micropolisj.presentation.client.score.accepting.FixedMapOffers",
          // founds a city for each try of a week to measure its land
          "micropolisj.presentation.client.score.weekly.WeeklyMap",
          // founds the city of the map of the week
          "micropolisj.presentation.client.score.weekly.WeeklyCities",
          // hands the founding of the map of the week from the window to WeeklyCities
          "micropolisj.presentation.client.score.weekly.WeeklyOffers",
          "micropolisj.presentation.painter.ComposeCityPainter",
          "micropolisj.presentation.painter.ComposeFilm",
          "micropolisj.presentation.painter.ComposeFilmStudio",
          "micropolisj.presentation.playtest.Films",
          "micropolisj.presentation.playtest.Pictures",
          "micropolisj.presentation.playtest.CityFounding",
          "micropolisj.presentation.playtest.PlayedCity",
          "micropolisj.presentation.playtest.SessionCommands",
          "micropolisj.presentation.playtest.check.SaveLoadCheck",
          // lets the keeper of the game watch the city of a replay
          "micropolisj.presentation.playtest.verify.RunWatcher",
          "micropolisj.presentation.playtest.picture.CityPainter",
          "micropolisj.presentation.playtest.picture.FilmStudio");

  /** Everything else reads and changes a city through the parts it is given. */
  private static final ArchRule ONLY_THE_COMPOSITION_KNOWS_THE_CITY =
      noClasses()
          .that(
              not(
                  describe(
                      "found, load, switch or paint whole cities",
                      (JavaClass type) ->
                          COMPOSITION.contains(type.getName().replaceFirst("\\$.*", "")))))
          .should()
          .dependOnClassesThat()
          .belongToAnyOf(City.class)
          .because("a class that takes the whole city can read and change all of it");

  @Test
  void onlyTheCompositionKnowsTheCity() {
    assertThat(violationsOf(ONLY_THE_COMPOSITION_KNOWS_THE_CITY))
        .as(ONLY_THE_COMPOSITION_KNOWS_THE_CITY.getDescription())
        .isEmpty();
  }
}
