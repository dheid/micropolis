package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** The city file a forecast loads its copy from. */
class RememberedCityFileTest {

  private static final String NAME = "town.cty";
  private static final byte[] CONTENT = "city".getBytes(UTF_8);

  private final RememberedCityFile file = new RememberedCityFile(NAME, CONTENT);

  @Test
  void readsTheContentItWasGiven() throws CommandException, IOException {
    assertThat(file.read(NAME).readAllBytes()).isEqualTo(CONTENT);
  }

  @Test
  void readsTheContentAgainAndAgain() throws CommandException, IOException {
    file.read(NAME).readAllBytes();

    assertThat(file.read(NAME).readAllBytes()).isEqualTo(CONTENT);
  }

  @Test
  void knowsNoOtherFile() {
    assertThatThrownBy(() -> file.read("other.cty")).hasMessageContaining(NAME);
  }

  @Test
  void writesNothing() {
    assertThatThrownBy(() -> file.toWrite(NAME)).hasMessageContaining("writes no files");
  }
}
