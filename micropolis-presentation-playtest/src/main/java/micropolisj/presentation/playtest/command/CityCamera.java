package micropolisj.presentation.playtest.command;

import micropolisj.presentation.playtest.answer.PictureOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Takes pictures of the city. */
@FunctionalInterface
public interface CityCamera {

  /** Takes the picture a command asks for. */
  PictureOutcome take(ScreenshotCommand command) throws CommandException;
}
