package micropolisj.presentation.playtest.check;

import java.util.Arrays;

/** Tells a failure of the game from one of the tester. */
public final class GameFailure {

  private static final String GAME_PACKAGE = "micropolisj.gameplay.";

  private GameFailure() {}

  public static boolean isFromGame(Throwable failure) {
    return Arrays.stream(failure.getStackTrace()).anyMatch(GameFailure::isGameCode);
  }

  /** A crash is placed where the game code threw it. */
  public static Observation observed(Throwable failure) {
    String place =
        Arrays.stream(failure.getStackTrace())
            .filter(GameFailure::isGameCode)
            .findFirst()
            .map(frame -> frame.getClassName() + "#" + frame.getMethodName())
            .orElse("");
    return new Observation(
        Check.EXCEPTION, failure.getClass().getSimpleName(), place, null, null, failure.toString());
  }

  private static boolean isGameCode(StackTraceElement frame) {
    return frame.getClassName().startsWith(GAME_PACKAGE);
  }
}
