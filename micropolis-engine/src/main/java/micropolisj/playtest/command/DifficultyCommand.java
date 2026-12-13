package micropolisj.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.playtest.answer.Difficulty;
import micropolisj.playtest.answer.DifficultyChange;
import micropolisj.playtest.protocol.CommandException;

/** Changes the difficulty. */
public record DifficultyCommand(@JsonProperty(required = true) Difficulty difficulty)
    implements Command<DifficultyChange> {

  @Override
  public DifficultyChange execute(Playing playing) throws CommandException {
    return playing.options().difficulty(difficulty);
  }
}
