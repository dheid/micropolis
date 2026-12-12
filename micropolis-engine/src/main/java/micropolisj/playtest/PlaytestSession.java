package micropolisj.playtest;

import java.io.File;
import java.io.IOException;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import micropolisj.engine.Micropolis;
import micropolisj.engine.generation.MapGenerator;
import micropolisj.engine.setting.GameLevel;
import org.jspecify.annotations.Nullable;

/** A city that only changes when a command says so. */
final class PlaytestSession implements Game {
  private final EventLog events = new EventLog();
  private int remainingSteps;
  private @Nullable Micropolis city;

  PlaytestSession(int maxSteps) {
    this.remainingSteps = maxSteps;
  }

  @Override
  public String execute(String command) throws CommandException {
    Arguments arguments = new Arguments(command);
    return switch (arguments.name()) {
      case "new" -> found(arguments);
      case "load" -> load(arguments);
      case "save" -> save(arguments);
      case "step" -> step(arguments);
      default -> arguments.choice(0, CityCommand.class).run(current(), arguments, events);
    };
  }

  @Override
  public boolean isStepLimitReached() {
    return remainingSteps == 0;
  }

  @Override
  public String summary() {
    return city == null ? "no city" : CityReport.status(city);
  }

  private Micropolis current() throws CommandException {
    if (city == null) {
      throw new CommandException("no city yet, start with new or load");
    }
    return city;
  }

  private void play(Micropolis next) {
    events.drain();
    next.addListener(events);
    city = next;
  }

  private String found(Arguments arguments) throws CommandException {
    long seed = arguments.seed(1);
    int level =
        arguments.has(2)
            ? arguments.number(2, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL)
            : GameLevel.MIN_LEVEL;
    Micropolis founded = new Micropolis(new Random(seed));
    new MapGenerator(founded).generateNewCity(seed);
    founded.setGameLevel(level);
    founded.setFunds(GameLevel.getStartingFunds(level));
    play(founded);
    return CityReport.status(founded);
  }

  private String load(Arguments arguments) throws CommandException {
    long seed = arguments.seed(1);
    String file = arguments.rest(2);
    Micropolis loaded = new Micropolis(new Random(seed));
    try {
      loaded.load(new File(file));
    } catch (IOException e) {
      throw new CommandException("cannot load " + file + ": " + e.getMessage(), e);
    }
    play(loaded);
    return CityReport.status(loaded);
  }

  private String save(Arguments arguments) throws CommandException {
    String file = arguments.rest(1);
    try {
      current().save(new File(file));
    } catch (IOException e) {
      throw new CommandException("cannot save " + file + ": " + e.getMessage(), e);
    }
    return "ok saved";
  }

  private String step(Arguments arguments) throws CommandException {
    Micropolis running = current();
    int wanted = arguments.number(1, 1, Integer.MAX_VALUE);
    Set<StopReason> stops = stops(arguments);
    events.drain();
    Advance advance =
        new CityClock(running, events).advance(Math.min(wanted, remainingSteps), stops);
    remainingSteps -= advance.steps();
    String stop =
        "done".equals(advance.stop()) && advance.steps() < wanted ? "limit" : advance.stop();
    String answer =
        "ok steps="
            + advance.steps()
            + " stop="
            + stop
            + " week="
            + running.getCityTime()
            + " funds="
            + running.getBudget().getTotalFunds()
            + " pop="
            + running.getCityPopulation()
            + events.drain();
    return StopReason.BUDGET.word().equals(stop)
        ? answer + " budget " + CityReport.budget(running)
        : answer;
  }

  private static Set<StopReason> stops(Arguments arguments) throws CommandException {
    if (!arguments.has(2)) {
      return EnumSet.complementOf(EnumSet.of(StopReason.MILESTONE));
    }
    Set<StopReason> stops = EnumSet.noneOf(StopReason.class);
    if (!"none".equals(arguments.word(2))) {
      for (String word : arguments.word(2).split(",", -1)) {
        stops.add(new Arguments(word).choice(0, StopReason.class));
      }
    }
    return stops;
  }
}
