package micropolisj.presentation.client.persistence;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.text.MessageFormat;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The names of city files as the player sees them. */
class CityFileNamesTest {
  private static final String NAME = "town";
  private static final File NAMED = new File("cities", NAME + ".cty");

  @Test
  void addsTheExtension() {
    assertThat(CityFileNames.withExtension(new File(NAME))).hasName(NAMED.getName());
  }

  @Test
  void keepsAnExistingExtension() {
    assertThat(CityFileNames.withExtension(NAMED)).isSameAs(NAMED);
  }

  @Test
  void namesACityWithoutItsExtension() {
    assertThat(CityFileNames.name(NAMED)).isEqualTo(NAME);
  }

  @Test
  void keepsANameWithoutExtension() {
    assertThat(CityFileNames.name(new File(NAME))).isEqualTo(NAME);
  }

  @Test
  void captionsAnUnnamedCity() {
    assertThat(CityFileNames.caption(Optional.empty()))
        .isEqualTo(STRINGS.getString("main.caption_unnamed_city"));
  }

  @Test
  void captionsANamedCityWithItsName() {
    assertThat(CityFileNames.caption(Optional.of(NAME)))
        .isEqualTo(MessageFormat.format(STRINGS.getString("main.caption_named_city"), NAME));
  }

  @Test
  void recognizesACityFileByItsExtension() {
    assertThat(CityFileNames.isCityFile("Berlin.cty")).isTrue();
  }

  @Test
  void rejectsOtherFilesAsCityFiles() {
    assertThat(CityFileNames.isCityFile("notes.txt")).isFalse();
  }

  @Test
  void namesTheFileInAMessage() {
    assertThat(CityFileNames.message("main.error_open_city", NAMED))
        .isEqualTo(
            MessageFormat.format(STRINGS.getString("main.error_open_city"), NAMED.getName()));
  }
}
