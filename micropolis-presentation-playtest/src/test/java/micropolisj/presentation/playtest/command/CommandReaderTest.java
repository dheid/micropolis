package micropolisj.presentation.playtest.command;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CommandReaderTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '`',
      textBlock =
          """
          {"command":"new"} | missing member "seed"
          {"command":"new","seed":"a"} | "seed" must be a whole number
          {"command":"new","seed":1.5} | "seed" must be a whole number
          {"command":"new","seed":1,"difficulty":"X"} | "difficulty" must be one of EASY, MEDIUM, HARD
          {"command":"set","option":"DISASTERS","enabled":3} | "enabled" must be true or false
          {"command":"load","seed":1,"file":{}} | "file" must be a string
          {"command":"step","steps":1,"stops":["RAIN"]} | "stops" must be one of DISASTER, BUDGET
          """)
  void saysWhatIsWrongInPlainWords(String line, String problem) {
    assertThatThrownBy(() -> new CommandReader().read(line))
        .isInstanceOf(CommandException.class)
        .hasMessageStartingWith(problem);
  }
}
