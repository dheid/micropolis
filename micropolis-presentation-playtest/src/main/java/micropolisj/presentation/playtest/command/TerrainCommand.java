package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Founds an empty city on the terrain of a text sketch. */
public record TerrainCommand(
    @JsonProperty(required = true) long seed, @JsonProperty(required = true) String file)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.session().foundOnTerrain(seed, file);
  }
}
