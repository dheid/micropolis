package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Optional;
import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The name of a city: given when it is founded, proposed and chosen when it is saved. */
class CityFilesNameTest {
  private static final String GENERATED = "Lakeview";

  @TempDir private Path dir;

  @Test
  void showsTheNameOfANewCity() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().started(game.getSecond(), CityOrigin.ofName(GENERATED));

    assertThat(game.getHost().getNames()).containsExactly(GENERATED);
  }

  @Test
  void proposesTheNameOfANewCityWhenSaving() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getFiles().started(game.getSecond(), CityOrigin.ofName(GENERATED));

    game.getFiles().save();

    assertThat(game.getPrompts().getProposed()).containsExactly("Lakeview.cty");
  }

  @Test
  void namesTheCityAsThePlayerSavesIt() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getFiles().started(game.getSecond(), CityOrigin.ofName(GENERATED));
    game.getPrompts().setFileToSave(Optional.of(game.file("My Town")));

    game.getFiles().save();

    assertThat(game.getHost().getNames()).last().isEqualTo("My Town");
  }

  @Test
  void keepsTheGeneratedNameWhenThePlayerDoesNotSave() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getFiles().started(game.getSecond(), CityOrigin.ofName(GENERATED));

    game.getFiles().save();

    assertThat(game.getHost().getNames()).last().isEqualTo(GENERATED);
  }

  @Test
  void proposesTheNameOfASavedCityWhenSavingItAsAnother() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getFiles().started(game.getSecond(), CityOrigin.ofFile(game.file("old.cty")));

    game.getFiles().saveAs();

    assertThat(game.getPrompts().getProposed()).containsExactly("old.cty");
  }

  @Test
  void proposesTheTitleOfASampleCityWhenSaving() {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getPrompts().setSampleToOpen(Optional.of(SampleCity.HAPPY_ISLE));
    game.getFiles().getSamples().load();

    game.getFiles().save();

    assertThat(game.getPrompts().getProposed()).containsExactly("Happy Isle.cty");
  }

  @Test
  void proposesNothingForAnUnnamedCity() {
    CityFilesFixture game = new CityFilesFixture(dir);

    game.getFiles().save();

    assertThat(game.getPrompts().getProposed()).containsExactly("");
  }
}
