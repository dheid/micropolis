package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.engine.Disaster;

/** Starts a disaster. */
record DisasterCommand(@JsonProperty(required = true) Disaster disaster)
    implements Command<ActionOutcome> {

  @Override
  public ActionOutcome execute(Playing playing) throws CommandException {
    return playing.play().disaster(disaster);
  }
}
