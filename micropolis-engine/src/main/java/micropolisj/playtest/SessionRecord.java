package micropolisj.playtest;

import micropolisj.engine.build.BuildInfo;

/** What a replay needs besides the commands: the game that played them and its limits. */
record SessionRecord(int protocol, String version, String build, int maxSteps, int maxCommands) {

  static SessionRecord current(int maxSteps, int maxCommands) {
    BuildInfo game = BuildInfo.current();
    return new SessionRecord(Protocol.VERSION, game.version(), game.build(), maxSteps, maxCommands);
  }
}
