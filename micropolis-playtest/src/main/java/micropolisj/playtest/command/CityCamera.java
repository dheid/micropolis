package micropolisj.playtest.command;

import micropolisj.playtest.answer.PictureOutcome;
import micropolisj.playtest.protocol.CommandException;

/** Takes pictures of the city. */
@FunctionalInterface
public interface CityCamera {

  /** Takes the picture a command asks for. */
  PictureOutcome take(ScreenshotCommand command) throws CommandException;
}
