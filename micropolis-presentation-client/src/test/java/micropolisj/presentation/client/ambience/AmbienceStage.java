package micropolisj.presentation.client.ambience;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.audio.SoundVariants;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;

/**
 * The ambience with a city and an output that a test steers. The view shows 40 by 30 tiles from the
 * upper left corner of the map, at the tile size that a game starts with.
 */
@Getter
final class AmbienceStage {
  private static final int TILE_SIZE = 16;

  private final FakeScheduler scheduler = new FakeScheduler();
  private final RecordingAmbienceOutput output = new RecordingAmbienceOutput();
  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final Set<String> missingFiles = new HashSet<>();
  private final Ambience ambience;
  @Setter private StagedCity city = new StagedCity();
  @Setter private GameMode mode = GameMode.MODERN;
  @Setter private MapLight light = MapLight.DAY;
  @Setter private boolean savingBattery;

  AmbienceStage() {
    view.resize(40 * TILE_SIZE, 30 * TILE_SIZE);
    ambience =
        new Ambience(
            output,
            new SoundVariants((set, name) -> filesOf(name), new Random(1)),
            scheduler,
            Clock.fixed(Instant.parse("2026-01-01T23:30:00Z"), ZoneOffset.UTC),
            new Random(1),
            view,
            () -> new AmbienceScene(city.source(), mode, light, savingBattery));
  }

  /** The game runs in sight with the settings of a new player. */
  void begin() {
    ambience.apply(GameOptions.defaults());
    ambience.follow(/* gameRunning= */ true, /* windowVisible= */ true);
  }

  /** The loops that are heard of a map that is covered by one tile. */
  Map<String, Float> loopsOver(int tile) {
    city.buildEverywhere(tile);
    begin();
    return output.getLoops();
  }

  /** Lets the ambience look at the view again for so long. */
  void pass(int seconds) {
    for (int millis = 0; millis < seconds * 1000; millis += Ambience.LOOK_MILLIS) {
      scheduler.elapse();
    }
  }

  void scrollToColumn(int column) {
    view.scrollTo(column * view.getTileSize(), 0);
  }

  void zoomTo(int tileSize) {
    view.zoomTo(tileSize, 0, 0);
  }

  private List<URL> filesOf(String name) {
    String sound = name.replace("ambience/", "");
    return missingFiles.contains(sound) ? List.of() : List.of(urlOf(sound));
  }

  /** Files of every name. */
  static SoundVariants variantsOfAll() {
    return new SoundVariants((set, name) -> List.of(urlOf(name)), new Random(1));
  }

  private static URL urlOf(String name) {
    try {
      return URI.create("file:/ambience/" + name + ".mp3").toURL();
    } catch (MalformedURLException e) {
      throw new IllegalArgumentException(name, e);
    }
  }
}
