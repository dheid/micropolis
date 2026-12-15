package micropolisj.presentation.client.sample;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityStorage;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * The sample cities of the original ({@code cities/SOURCE.md}). Their names are proper names, so
 * only the descriptions are localized. They are read from the game itself and never written.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum SampleCity {
  BAD_NEWS("badnews", "Bad News"),
  BLUEBIRD("bluebird", "Bluebird"),
  BRUCE("bruce", "Bruce"),
  DEADWOOD("deadwood", "Deadwood"),
  FINNIGAN("finnigan", "Finnigan"),
  FREDS("freds", "Fred's"),
  HAIGHT("haight", "Haight"),
  HAPPY_ISLE("happisle", "Happy Isle"),
  JOFFBURG("joffburg", "Joffburg"),
  KAMAKURA("kamakura", "Kamakura"),
  KOBE("kobe", "Kobe"),
  KOWLOON("kowloon", "Kowloon"),
  KYOTO("kyoto", "Kyoto"),
  LINECITY("linecity", "Linecity"),
  MED_ISLE("med_isle", "Med Isle"),
  NDULLS("ndulls", "Ndulls"),
  NEAT_MAP("neatmap", "Neat Map"),
  RADIAL("radial", "Radial"),
  SENRI("senri", "Senri"),
  SOUTHPAC("southpac", "Southpac"),
  SPLATS("splats", "Splats"),
  WET_CITY("wetcity", "Wet City"),
  YOKOHAMA("yokohama", "Yokohama");

  private final String file;
  @Getter private final String title;

  public String description() {
    return GuiStrings.STRINGS.getString("sample." + file);
  }

  /** The city file as it is shipped with the game; the caller closes it. */
  public InputStream shippedFile() {
    InputStream in = SampleCity.class.getResourceAsStream("/cities/" + file + ".cty");
    checkState(in != null, "Missing sample city %s", file);
    return in;
  }

  /**
   * Replaces the city of {@code storage} with this sample city. The engine reads files only, so it
   * loads a copy that is deleted again.
   */
  public void loadInto(CityStorage storage) {
    try (InputStream shipped = shippedFile()) {
      Path copy = Files.createTempFile("micropolis-sample", ".cty");
      try {
        Files.copy(shipped, copy, StandardCopyOption.REPLACE_EXISTING);
        storage.open(copy);
      } finally {
        Files.delete(copy);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read sample city " + file, e);
    }
  }
}
