package micropolisj.presentation.client.score.sector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.bestcity.BestCityRow;
import micropolisj.presentation.client.notification.MessageLine;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.keeping.WatchedRun;
import org.jspecify.annotations.Nullable;

/** A city whose years a test closes, watched against the results of the list. */
final class WatchedSectors implements CityEventSource {

  @Getter(AccessLevel.PACKAGE)
  private final LocalScores scores = new LocalScores();

  @Getter(AccessLevel.PACKAGE)
  private final MessageLog messages = new MessageLog();

  @Getter(AccessLevel.PACKAGE)
  private final BestCityRow row = new BestCityRow();

  private final BestCityWatch watch;
  private final List<CityListener> listeners = new ArrayList<>();
  private final List<Integer> points = new ArrayList<>();

  @Setter(AccessLevel.PACKAGE)
  private @Nullable RunState run;

  @Setter(AccessLevel.PACKAGE)
  private GameMode mode = GameMode.MODERN;

  /** The city time. */
  @Setter(AccessLevel.PACKAGE)
  private int week;

  /** A city watched against a list that is read at once. */
  WatchedSectors() {
    watch = new BestCityWatch(task -> task.accept(scores), messages, row);
  }

  /** A city watched against a list that is read when the test says so. */
  WatchedSectors(LaterList list) {
    watch = new BestCityWatch(list, messages, row);
  }

  /** Lets the watch follow the city with a run that has closed years with these points. */
  WatchedSectors followed(Integer... closed) {
    points.clear();
    points.addAll(List.of(closed));
    run = RivalFixtures.run(RunStart.NEW_MAP, points, Set.of());
    return follow();
  }

  /** Lets the watch follow the city as it is. */
  WatchedSectors follow() {
    watch.accept(
        new WatchedRun(
            this,
            () -> Optional.ofNullable(run),
            () -> week,
            () -> 0L,
            Optional::empty,
            () -> "Springfield",
            state -> {
              throw new UnsupportedOperationException("no result is entered here");
            },
            () -> mode));
    return this;
  }

  /** Closes years up to these points, each told by a census as the city does. */
  void close(Integer... more) {
    Arrays.stream(more)
        .forEach(value -> {
          points.add(value);
          tellYears();
        });
  }

  /** The city is brought back to the end of this year. */
  void goBack(int years) {
    points.subList(years, points.size()).clear();
    tellYears();
  }

  /** Another state of the run, as a loaded file brings it. */
  void load(Integer... closed) {
    points.clear();
    points.addAll(List.of(closed));
    tellYears();
  }

  void changeOptions() {
    listeners.forEach(CityListener::optionsChanged);
  }

  List<String> lines() {
    return messages.lines().stream().map(MessageLine::text).toList();
  }

  private void tellYears() {
    run = RivalFixtures.run(RunStart.NEW_MAP, points, Set.of());
    listeners.forEach(CityListener::censusChanged);
  }

  @Override
  public void subscribe(CityListener listener) {
    listeners.add(listener);
  }

  @Override
  public void unsubscribe(CityListener listener) {
    listeners.remove(listener);
  }
}
