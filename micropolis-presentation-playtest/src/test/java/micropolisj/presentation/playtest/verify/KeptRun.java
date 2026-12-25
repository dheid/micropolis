package micropolisj.presentation.playtest.verify;

import com.google.common.base.Preconditions;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.keeping.RecordAtMark;
import micropolisj.presentation.client.score.keeping.ScoreKeeper;
import micropolisj.presentation.client.score.keeping.WatchedRun;

/** A town played with the keeper of the game watching, which keeps its records on disk. */
final class KeptRun {

  private final Path folder;

  private final KeptScores scores;

  private final ScoreKeeper keeper;

  private PlayedCity town;

  KeptRun(Path folder) {
    this.folder = folder;
    Clock clock = new TickingClock(Duration.ZERO);
    scores = new KeptScores(folder, clock, Runnable::run);
    keeper =
        new ScoreKeeper(scores, clock, new RecordAtMark(scores, () -> current().recordIfKept()));
    play(Foundings.newMap());
    Runs.build(town.getHand());
  }

  PlayedCity current() {
    return Preconditions.checkNotNull(town);
  }

  /** Goes on with this city, as after it was opened again. */
  void play(PlayedCity played) {
    town = played;
    City city = played.getCity();
    keeper.follow(
        WatchedRun.ofParts(
            city.getCityEvents(),
            city.getRun(),
            city.getEvaluation(),
            city.getSimulation().time(),
            () -> "Town",
            city.getHistory().getChronicle(),
            city.getBudget(),
            city.getSettings()));
  }

  /** The result of ten years that the keeper entered. */
  ScoreEntry tenYears() {
    return scores
        .entries(
            new ScoreBoard(
                ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 0, /* aided= */ false))
        .getFirst();
  }

  /** The kept file of that result. */
  byte[] keptFile() {
    try {
      return Files.readAllBytes(
          folder.resolve("scores/" + tenYears().runId() + "-after-10-years.moves"));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
