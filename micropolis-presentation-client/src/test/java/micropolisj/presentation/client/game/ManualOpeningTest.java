package micropolisj.presentation.client.game;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.prompt.FakePrompts;
import org.junit.jupiter.api.Test;

class ManualOpeningTest {
  private static final String GERMAN_MANUAL = "https://micropolis.daniel-heid.de/de/manual/";

  private final FakePrompts prompts = new FakePrompts();

  @Test
  void opensTheManualInTheLanguageOfThePlayer() {
    List<URI> opened = new ArrayList<>();

    ManualOpening.openManual(opened::add, prompts, Locale.GERMANY);

    assertThat(opened).containsExactly(URI.create(GERMAN_MANUAL));
  }

  @Test
  void saysNothingWhenTheBrowserStarts() {
    ManualOpening.openManual(address -> true, prompts, Locale.GERMANY);

    assertThat(prompts.getInformation()).isEmpty();
  }

  @Test
  void showsTheAddressWhenNoBrowserStarts() {
    ManualOpening.openManual(address -> false, prompts, Locale.GERMANY);

    assertThat(prompts.getInformation())
        .containsExactly(STRINGS.getString("about.no_browser") + "\n" + GERMAN_MANUAL);
  }
}
