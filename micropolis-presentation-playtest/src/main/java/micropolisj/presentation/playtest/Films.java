package micropolisj.presentation.playtest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.answer.FilmOutcome;
import micropolisj.presentation.playtest.command.FilmCommand;
import micropolisj.presentation.playtest.command.ToolCommand;
import micropolisj.presentation.playtest.picture.Film;
import micropolisj.presentation.playtest.picture.FilmRequest;
import micropolisj.presentation.playtest.picture.FilmStudio;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.jspecify.annotations.Nullable;

/** The films of a session, which go into its report folder. */
@RequiredArgsConstructor
final class Films {

  private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,60}");

  private final @Nullable FilmStudio studio;
  private final Function<List<String>, Process> starter;
  private final ReportFolder report;
  private final PlayedCity played;
  private final SessionCommands session;
  private final PlayCommands play;
  private int count;

  /** Advances the city as the command says and films it meanwhile. */
  FilmOutcome make(City city, FilmCommand command) throws CommandException {
    FilmStudio filming = ready(command);
    PlayedParts parts = played.current();
    FilmRequest request =
        FilmFraming.request(
            parts.map().getWidth(),
            parts.map().getHeight(),
            parts.settings().getOptions().mode(),
            command);
    Path file = report.file(fileName(city, command.name()));
    try (VideoEncoder video =
            new VideoEncoder(
                starter,
                file,
                request.area().width() * request.tileSize(),
                request.area().height() * request.tileSize(),
                request.framesPerSecond());
        Film film = filming.open(city, request)) {
      AtomicInteger frames = new AtomicInteger();
      Consumer<byte[]> sink =
          frame -> {
            video.write(frame);
            frames.incrementAndGet();
          };
      ToolCommand tool = command.tool();
      if (tool != null) {
        play.tool(tool, film::built);
      }
      int steps = session.step(command.steps(), Set.of(), () -> film.animated(sink)).steps();
      video.finish();
      return new FilmOutcome(
          file.toString(), frames.get(), (double) frames.get() / request.framesPerSecond(), steps);
    } catch (IOException | UncheckedIOException e) {
      throw new CommandException("cannot make the film: " + e.getMessage(), e);
    }
  }

  private FilmStudio ready(FilmCommand command) throws CommandException {
    if (!report.isKept()) {
      throw new CommandException("films need the option --report");
    }
    if (studio == null) {
      throw new CommandException("this program cannot draw, start it from the game JAR");
    }
    if (session.isStepLimitReached()) {
      throw new CommandException("the step limit of the session is reached");
    }
    Range.require(command.steps(), 1, Integer.MAX_VALUE);
    return studio;
  }

  private String fileName(City city, @Nullable String name) throws CommandException {
    count++;
    if (name == null) {
      return "seed"
          + played.getSeed()
          + "-week"
          + city.getSimulation().time().getCityTime()
          + "-film-"
          + count
          + ".mp4";
    }
    if (!NAME.matcher(name).matches()) {
      throw new CommandException("name takes letters, digits, - and _ only");
    }
    return name + ".mp4";
  }
}
