package micropolisj.presentation.client.maplook.motion.curve;

import lombok.AccessLevel;
import lombok.Getter;

/**
 * The course of an aircraft without its swings. The simulation knows only eight headings, so an
 * aircraft whose target lies between two of them turns from one to the other and back all the way.
 * Drawn like this it would fly in waves; the heading between the two is its real course.
 */
final class SteadyCourse {
  /** A heading that lasts for more steps than this is no swing; the aircraft turned. */
  private final int longestSwing;

  @Getter(AccessLevel.PACKAGE)
  private int heading;

  private int headingBefore;
  private int steps;
  private boolean isSwinging;

  /** A course that so far went {@code first}; a {@code longestSwing} of 0 lets every turn pass. */
  SteadyCourse(int longestSwing, int first) {
    this.longestSwing = longestSwing;
    heading = first;
    headingBefore = first;
  }

  /** The next step went {@code next}; the angles may be in any unit. */
  void add(int next) {
    if (next == heading) {
      steps++;
      if (steps > longestSwing) {
        isSwinging = false;
        headingBefore = heading;
      }
      return;
    }
    isSwinging = longestSwing > 0 && next == headingBefore;
    headingBefore = heading;
    heading = next;
    steps = 1;
  }

  /** The heading, or the middle of the two between which the aircraft swings. */
  int getCourse() {
    return isSwinging ? (heading + headingBefore) / 2 : heading;
  }
}
