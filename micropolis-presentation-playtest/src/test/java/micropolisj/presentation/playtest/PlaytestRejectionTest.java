package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Commands that a session cannot carry out. */
class PlaytestRejectionTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @ParameterizedTest
  @ValueSource(
      strings = {
        "not json",
        "[null]",
        "{}",
        "{'command':'fly'}",
        "{'command':'new'}",
        "{'command':'new','seed':'x'}",
        "{'command':'new','seed':1.5}",
        "{'command':'new','seed':1,'difficulty':1}",
        "{'command':'new','seed':1,'colour':2}",
        "{'command':'step','steps':0}",
        "{'command':'step','steps':1,'stops':['RAIN']}",
        "{'command':'tool','tool':'SWORD','x':1,'y':1}",
        "{'command':'tool','tool':'QUERY','x':1,'y':1}",
        "{'command':'tool','tool':'CHALK','x':1,'y':1}",
        "{'command':'tool','tool':'ERASER','x':1,'y':1}",
        "{'command':'tool','tool':'ROADS','x':500,'y':1}",
        "{'command':'tool','tool':'ROADS','x':1}",
        "{'command':'tool','tool':'ROADS','x':1,'y':1,'toX':5}",
        "{'command':'tax','percent':21}",
        "{'command':'funding','department':'SEWER','percent':10}",
        "{'command':'funding','department':'ROAD','percent':101}",
        "{'command':'set','option':'SOUND','enabled':true}",
        "{'command':'set','option':'DISASTERS'}",
        "{'command':'disaster','disaster':'MELTDOWN'}",
        "{'command':'disaster','disaster':'RAIN'}",
        "{'command':'map','x':119,'y':0,'width':2,'height':1}",
        "{'command':'map','x':1,'y':1}",
        "{'command':'map','x':0,'y':0,'width':120,'height':100}",
        "{'command':'status','full':'half'}",
        "{'command':'save'}",
        "{'command':'load','seed':1,'file':'/no/such/file'}",
        "{'command':'save','file':'/no/such/folder/city'}"
      })
  void rejectsWhatItCannotDo(String command) throws CommandException {
    run(session, NEW_CITY);

    assertThatThrownBy(() -> run(session, command)).isInstanceOf(CommandException.class);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{'command':'step','steps':1}",
        STATUS,
        "{'command':'map'}",
        "{'command':'tax','percent':7}"
      })
  void needsACityFirst(String command) {
    assertThatThrownBy(() -> run(session, command)).isInstanceOf(CommandException.class);
  }
}
