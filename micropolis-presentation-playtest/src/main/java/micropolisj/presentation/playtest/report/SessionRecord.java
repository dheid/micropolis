package micropolisj.presentation.playtest.report;

import micropolisj.gameplay.build.BuildInfo;
import micropolisj.presentation.playtest.protocol.Protocol;

/** What a replay needs besides the commands: the game that played them and its limits. */
public record SessionRecord(
    int protocol, String version, String build, int maxSteps, int maxCommands) {

  public static SessionRecord current(int maxSteps, int maxCommands) {
    BuildInfo game = BuildInfo.current();
    return new SessionRecord(Protocol.VERSION, game.version(), game.build(), maxSteps, maxCommands);
  }
}
