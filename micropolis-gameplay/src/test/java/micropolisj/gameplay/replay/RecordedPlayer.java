package micropolisj.gameplay.replay;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Random;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.MoveLog;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.ToolHistory;
import org.jspecify.annotations.Nullable;

/**
 * Plays a city as the game does and records it, so that a test can replay the record. It uses the
 * city directly and nothing of the replay, so that both can be compared.
 */
final class RecordedPlayer {

  private static final long ID = 4711;

  private final long seed;
  private final int level;
  private final GameMode mode;

  @Getter(AccessLevel.PACKAGE)
  private City city;

  @Getter(AccessLevel.PACKAGE)
  private ToolHistory strokes = new ToolHistory(ToolHistory.UNDO_LIMIT);

  private long frames;

  @Getter(AccessLevel.PACKAGE)
  private final MoveLog log = new MoveLog(() -> frames);

  /** Founds a city on a generated map, as the "new city" window does. */
  RecordedPlayer(long seed, GameMode mode, int level) {
    this.seed = seed;
    this.mode = mode;
    this.level = level;
    city = new City(new Random(99));
    city.getSettings().setMode(mode);
    city.getRun().plant(seed);
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity();
    city.getSettings().setMode(mode);
    city.getSettings().setGameLevel(level);
    city.getBudget().setTotalFunds(GameLevel.getStartingFunds(level));
    RunFoundings.begin(city, RunStart.NEW_MAP, seed, ID);
    keepMomentsBeforeDisasters();
  }

  void run(int count) {
    for (int i = 0; i < count; i++) {
      frames++;
      city.getSimulation().step().animate();
    }
  }

  /** Saves the city and opens it again, as a player who goes on another day does. */
  void reload(long newSeed) {
    byte[] saved = city.getStorage().toBytes();
    City opened = new City(new Random(99));
    try {
      opened.getStorage().open(new ByteArrayInputStream(saved));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    log.note(ReloadMove.opening(newSeed, ReplayForm.bytesOf(opened)));
    opened.getRun().plant(newSeed);
    city = opened;
    strokes = new ToolHistory(ToolHistory.UNDO_LIMIT);
    keepMomentsBeforeDisasters();
  }

  RunRecord record() {
    long after = log.getFramesSinceLastMove();
    Set<CityRule> rules = mode.startingRules();
    return new RunRecord(
        RunStart.NEW_MAP, null, seed, ID, level, mode, rules, log.getMoves(), after);
  }

  private void keepMomentsBeforeDisasters() {
    City kept = city;
    kept.getCityEvents()
        .subscribe(
            new CityListener() {
              @Override
              public void disasterStarting() {
                kept.getStorage().getCheckpoints().capture();
                log.note(new DisasterCaptureMove());
              }

              @Override
              public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
                // no matter to the record
              }

              @Override
              public void citySound(Sound sound, CityLocation loc) {
                // no matter to the record
              }

              @Override
              public void fundsChanged() {
                // no matter to the record
              }

              @Override
              public void optionsChanged() {
                // no matter to the record
              }
            });
  }
}
