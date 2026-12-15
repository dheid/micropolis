package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Optional;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Opening the sample cities. */
class SampleCityOpeningTest {
  private final GameFixture game = new GameFixture();

  private void openSample() {
    game.getPrompts().setSampleToOpen(Optional.of(SampleCity.KOWLOON));
    game.getFiles().getSamples().load();
  }

  @Test
  void showsTheChosenCity() {
    City before = game.city();

    openSample();

    assertThat(game.city()).isNotSameAs(before);
  }

  @Test
  void namesTheCityInTheCaption() {
    openSample();

    assertThat(game.getShownCaption())
        .isEqualTo(
            MessageFormat.format(
                GuiStrings.STRINGS.getString("main.caption_named_city"), "Kowloon"));
  }

  @Test
  void asksForANewNameWhenSaving(@TempDir Path dir) {
    openSample();
    File target = dir.resolve("mine.cty").toFile();
    game.getPrompts().setFileToSave(Optional.of(target));

    game.getFiles().save();

    assertThat(target).isFile();
  }

  @Test
  void keepsTheCityWhenNoneIsChosen() {
    City before = game.city();

    game.getFiles().getSamples().load();

    assertThat(game.city()).isSameAs(before);
  }

  @Test
  void asksBeforeDiscardingUnsavedChanges() {
    game.getChanges().playerActed();

    openSample();

    assertThat(game.getPrompts().getShown()).containsExactly("save?");
  }
}
