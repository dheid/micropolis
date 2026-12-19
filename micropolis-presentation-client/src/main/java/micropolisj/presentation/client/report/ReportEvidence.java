package micropolisj.presentation.client.report;

import java.util.List;
import java.util.stream.Collectors;
import micropolisj.presentation.client.notification.MessageLine;
import micropolisj.presentation.client.setting.GameOptions;

/**
 * What the game itself knows about a problem, in English, as far as it is its own text.
 *
 * @param trace the stack trace of an unexpected error, empty if there was none
 * @param actions what the player did last
 * @param details the state of the game and the computer, one fact in a line
 * @param log the last warnings and errors
 */
public record ReportEvidence(String trace, String actions, String details, String log) {

  private static final int MESSAGES = 10;

  static ReportEvidence gather(
      String trace, SessionRecord session, GameState state, SystemFacts system) {
    return new ReportEvidence(
        trace,
        session.getActions().text(),
        String.join(
            "\n",
            "Installed as: " + system.installation(),
            "Desktop: " + system.desktop(),
            "Display: " + state.display(),
            "Memory: " + system.memory(),
            "Running for: " + session.age().toMinutes() + " min",
            "Settings: " + settings(state.options()),
            "City: " + state.city(),
            "Last messages: " + lastOf(state.messages())),
        session.getLog().text());
  }

  /** The stack trace, then the log, which repeats it no more. */
  String logs() {
    if (trace.isEmpty()) {
      return log;
    }
    String others = log.replace(trace, "(the error above)\n");
    return others.isEmpty() ? trace : trace + "\n" + others;
  }

  // a record writes its components as name=value, so that a new setting is in the report at once
  private static String settings(GameOptions options) {
    String text = options.toString();
    return text.substring(text.indexOf('[') + 1, text.length() - 1);
  }

  private static String lastOf(List<MessageLine> messages) {
    return messages.stream()
        .skip(Math.max(0, messages.size() - MESSAGES))
        .map(line -> line.date() + " " + line.text())
        .collect(Collectors.joining("; "));
  }
}
