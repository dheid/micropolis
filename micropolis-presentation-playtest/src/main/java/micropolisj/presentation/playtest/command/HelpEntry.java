package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A command as an example to copy.
 *
 * @param does what it does or takes; left out where the name of the command says it
 */
record HelpEntry(Command<?> example, @JsonInclude(JsonInclude.Include.NON_EMPTY) String does) {

  /** An entry for a command whose name says what it does. */
  HelpEntry(Command<?> example) {
    this(example, "");
  }
}
