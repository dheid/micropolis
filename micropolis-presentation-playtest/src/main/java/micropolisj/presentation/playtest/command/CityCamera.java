package micropolisj.presentation.playtest.command;

import micropolisj.presentation.playtest.answer.FilmOutcome;
import micropolisj.presentation.playtest.answer.PictureOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Takes pictures and films of the city. */
public interface CityCamera {

  /** Takes the picture a command asks for. */
  PictureOutcome take(ScreenshotCommand command) throws CommandException;

  /** Makes the film a command asks for. */
  FilmOutcome film(FilmCommand command) throws CommandException;
}
