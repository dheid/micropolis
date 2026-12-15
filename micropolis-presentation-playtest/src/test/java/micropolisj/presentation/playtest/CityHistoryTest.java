package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.UncheckedIOException;
import micropolisj.presentation.playtest.answer.SaveOutcome;
import micropolisj.presentation.playtest.command.LoadCommand;
import micropolisj.presentation.playtest.command.SaveCommand;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** What a session remembers of its city, so that a forecast can play it again. */
class CityHistoryTest {

  private static final String FILE = "town.cty";

  private final CityHistory history = new CityHistory(new VanishingFiles());

  @Test
  void aCityLoadedFromAFileThatVanishedCannotBeRemembered() {
    assertThatThrownBy(() -> history.record(new LoadCommand(1, FILE), new SaveOutcome(FILE)))
        .isInstanceOf(UncheckedIOException.class)
        .hasMessageContaining(FILE);
  }

  @Test
  void aCommandThatOnlyLooksIsNotPlayedAgain() throws CommandException {
    history.record(new SaveCommand(FILE), new SaveOutcome(FILE));

    assertThat(history.replay().summary()).isNull();
  }
}
