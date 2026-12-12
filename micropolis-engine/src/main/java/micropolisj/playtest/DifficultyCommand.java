package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Changes the difficulty. */
record DifficultyCommand(@JsonProperty(required = true) Difficulty difficulty)
    implements Command<DifficultyChange> {

  @Override
  public DifficultyChange execute(Playing playing) throws CommandException {
    return playing.options().difficulty(difficulty);
  }
}
