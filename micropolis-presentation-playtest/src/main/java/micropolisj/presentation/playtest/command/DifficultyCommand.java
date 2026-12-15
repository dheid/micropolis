package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.Difficulty;
import micropolisj.presentation.playtest.answer.DifficultyChange;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Changes the difficulty. */
public record DifficultyCommand(@JsonProperty(required = true) Difficulty difficulty)
    implements Command<DifficultyChange> {

  @Override
  public DifficultyChange execute(Playing playing) throws CommandException {
    return playing.options().difficulty(difficulty);
  }
}
