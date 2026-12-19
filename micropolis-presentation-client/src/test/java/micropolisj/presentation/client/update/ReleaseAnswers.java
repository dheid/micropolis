package micropolisj.presentation.client.update;

/** What the tests of the update check let GitHub answer, and how they run the check. */
final class ReleaseAnswers {
  static final String RUNNING = "2.9.0";
  static final String TAG = "v2.10.0";
  static final String PAGE = "https://github.com/dheid/micropolis/releases/tag/v2.10.0";

  private ReleaseAnswers() {}

  /** The answer for a published release. */
  static String release(String tag, String page) {
    return json(tag, page, "false", "false");
  }

  /** The answer with the given flags, which are the JSON literals {@code true} or {@code false}. */
  static String json(String tag, String page, String draft, String prerelease) {
    return "{\"tag_name\":\""
        + tag
        + "\",\"html_url\":\""
        + page
        + "\",\"draft\":"
        + draft
        + ",\"prerelease\":"
        + prerelease
        + ",\"assets\":[{\"id\":1}]}";
  }

  static UpdateResult run(String running, ReleaseSource source) {
    return new UpdateCheck(source, running).run();
  }

  static UpdateResult runAgainst(String running, String body) {
    return run(running, () -> body);
  }
}
