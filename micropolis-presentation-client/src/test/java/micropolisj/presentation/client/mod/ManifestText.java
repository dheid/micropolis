package micropolisj.presentation.client.mod;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Manifests for the tests, one member per line, so that a test can name the line. */
final class ManifestText {

  /** The line of the first member that {@link #with} adds. */
  static final int ADDED_LINE = 9;

  /** The shortest manifest that is valid. */
  static final String VALID =
      """
      {
        "formatVersion": 1,
        "id": "night-city",
        "name": "Night City",
        "version": "1.2.0",
        "authors": ["Ada"],
        "license": "CC-BY-4.0",
        "description": "Darker pictures"
      }
      """;

  private ManifestText() {}

  /** The valid manifest with more members. */
  static String with(String members) {
    return VALID.replace("pictures\"\n", "pictures\",\n" + members + "\n");
  }

  /** The valid manifest with one text replaced, which must occur in it. */
  static String replacing(String original, String replacement) {
    if (!VALID.contains(original)) {
      throw new IllegalArgumentException(original);
    }
    return VALID.replace(original, replacement);
  }

  static ModReading<ModManifest> read(String json) {
    return ModManifestReader.read(json.getBytes(UTF_8));
  }
}
