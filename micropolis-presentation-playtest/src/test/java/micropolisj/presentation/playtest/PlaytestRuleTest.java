package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY_7;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.persistence.CityFile;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.statistics.History;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;

/** The command {@code rule} switches one rule of the modern mode, and its answer names the rule. */
class PlaytestRuleTest {

  private static final String MODERN = "{'command':'set','option':'MODERN_MODE','enabled':true}";
  private static final String STEADY_OFF =
      "{'command':'rule','rule':'STEADY_ZONES','enabled':false}";
  private static final String UNKNOWN_RULE =
      "{'command':'rule','rule':'NO_SUCH_RULE','enabled':false}";

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void switchesTheRuleOff() throws CommandException, IOException {
    assertThat(rulesSaved("switchesTheRuleOff", MODERN, STEADY_OFF))
        .doesNotContain(CityRule.STEADY_ZONES);
  }

  @Test
  void keepsEveryOtherRuleAsItWas() throws CommandException, IOException {
    assertThat(rulesSaved("keepsEveryOtherRule", MODERN, STEADY_OFF))
        .isEqualTo(EnumSet.complementOf(EnumSet.of(CityRule.STEADY_ZONES)));
  }

  @Test
  void answersTheRuleAndWhetherItIsOn() throws CommandException {
    assertThat(run(session, NEW_CITY_7, MODERN, STEADY_OFF))
        .isEqualTo("{\"rule\":\"STEADY_ZONES\",\"enabled\":false}");
  }

  @Test
  void refusesRulesInAClassicCity() {
    assertThatThrownBy(() -> run(session, NEW_CITY_7, STEADY_OFF))
        .isInstanceOf(CommandException.class)
        .hasMessage("The rules need the modern mode");
  }

  @Test
  void rejectsAnUnknownRule() {
    assertThatThrownBy(() -> run(session, NEW_CITY_7, MODERN, UNKNOWN_RULE))
        .isInstanceOf(CommandException.class);
  }

  @Test
  void helpShowsTheCommand() throws CommandException {
    assertThat(run(session, "{'command':'help'}"))
        .contains("{\"command\":\"rule\",\"rule\":\"STEADY_ZONES\",\"enabled\":false}");
  }

  /** Plays the commands, saves the city in the build folder and returns the rules it stores. */
  private Set<CityRule> rulesSaved(String name, String... commands)
      throws CommandException, IOException {
    Path file = Path.of("build", "playtest-rules", name + ".cty");
    Files.createDirectories(file.getParent());
    String save = "{'command':'save','file':" + SessionRun.quoted(file) + "}";
    String[] played = new String[commands.length + 2];
    played[0] = NEW_CITY_7;
    System.arraycopy(commands, 0, played, 1, commands.length);
    played[played.length - 1] = save;
    run(session, played);
    char[][] map = new char[CityMap.DEFAULT_HEIGHT][CityMap.DEFAULT_WIDTH];
    return CityFile.read(file, map, new History()).rules();
  }
}
