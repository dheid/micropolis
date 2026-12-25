package micropolisj.gameplay.replay;

import lombok.Getter;

/** A record that was refused. */
public final class ReplayException extends Exception {

  private static final long serialVersionUID = 1L;

  /** What is wrong with the record. */
  @Getter private final ReplayProblem problem;

  ReplayException(ReplayProblem problem, String message) {
    super(message);
    this.problem = problem;
  }

  ReplayException(ReplayProblem problem, String message, Throwable cause) {
    super(message, cause);
    this.problem = problem;
  }
}
