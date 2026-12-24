package micropolisj.presentation.client.music;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;
import micropolisj.presentation.client.setting.MusicStyle;

/** The music with a city, a clock and an output that a test steers. */
@Getter
final class MusicStage {
  private static final Duration PIECE = Duration.ofSeconds(270);

  private final FakeScheduler scheduler = new FakeScheduler();
  private final SteppingClock clock = new SteppingClock();
  private final RecordingMusicOutput output = new RecordingMusicOutput();
  private final BackgroundMusic music;

  /** The disasters that go on in the city. */
  private final Set<Disaster> dangers = EnumSet.noneOf(Disaster.class);

  @Setter private Object city = new Object();
  @Setter private GameMode mode = GameMode.MODERN;
  @Setter private int cityClass;
  @Setter private boolean inhabited = true;
  @Setter private MapLight light = MapLight.DAY;
  @Setter private boolean classicModeMusic;
  @Setter private MusicStyle style = MusicStyle.MODERN;

  /** A game that continued a city, so that the music of the city plays once it is switched on. */
  MusicStage(String... pieces) {
    this(repertoireOf(pieces));
    music.begin(/* cityContinued= */ true);
  }

  private MusicStage(MusicRepertoire repertoire) {
    music =
        new BackgroundMusic(
            output,
            repertoire,
            scheduler,
            clock,
            new Random(1),
            () -> new MusicScene(city, mode, cityClass, inhabited, light, dangers::contains));
  }

  /** A game whose window does not show yet. */
  static MusicStage beforeTheStart(String... pieces) {
    return new MusicStage(repertoireOf(pieces));
  }

  /** Opens the start dialog with the music switched on. */
  void openStartDialog() {
    play();
    music.begin(/* cityContinued= */ false);
  }

  /** Replaces the city as founding, loading and choosing a scenario do. */
  void beginGame(GameMode modeOfCity) {
    city = new Object();
    mode = modeOfCity;
    play();
  }

  static MusicRepertoire repertoireOf(String... pieces) {
    List<String> existing = List.of(pieces);
    return new MusicRepertoire(
        name -> existing.contains(name) ? Optional.of(fileOf(name)) : Optional.empty());
  }

  /** Switches the music on, which also tells it of a changed city. */
  void play() {
    music.apply(getChosenOptions().withMusic(true));
  }

  void switchOff() {
    music.apply(getChosenOptions().withMusic(false));
  }

  private GameOptions getChosenOptions() {
    return GameOptions.defaults().withClassicModeMusic(classicModeMusic).withMusicStyle(style);
  }

  /** Lets the piece that plays report its coming end and then its end. */
  void finishPiece() {
    MusicListener listener = output.getListener();
    clock.advance(PIECE.minus(MusicOutput.CROSSFADE));
    listener.endingSoon();
    clock.advance(MusicOutput.CROSSFADE);
    listener.ended();
  }

  /** Lets the time of the scheduled wake-up pass and returns it. */
  Duration wake() {
    Duration delay = Duration.ofMillis(scheduler.getRequestedDelay());
    clock.advance(delay);
    scheduler.elapse();
    return delay;
  }

  List<String> played() {
    return output.getPlayed();
  }

  private static URL fileOf(String name) {
    try {
      return URI.create("file:/music/" + name + ".mp3").toURL();
    } catch (MalformedURLException e) {
      throw new IllegalArgumentException(name, e);
    }
  }
}
