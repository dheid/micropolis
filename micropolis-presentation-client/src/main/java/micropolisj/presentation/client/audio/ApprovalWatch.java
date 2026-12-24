package micropolisj.presentation.client.audio;

import java.util.Optional;

/**
 * Notices when the approval of the mayor rises above or falls below what the crowd reacts to. Each
 * of the two is noticed again only after the approval has been ten points on the other side, and no
 * two come within a year. The first approval of a city is only the starting point.
 */
final class ApprovalWatch {
  private static final int CHEERING_ABOVE = 75;
  private static final int BOOING_BELOW = 25;
  private static final int WAY_BACK = 10;

  // in city time, which counts weeks
  private static final int WEEKS_APART = 48;

  private static final int NEVER = -WEEKS_APART;

  private boolean started;
  private boolean mayCheer;
  private boolean mayBoo;
  private int heardAt = NEVER;

  /** What the crowd does about the approval of the surveyed city, if anything. */
  Optional<CrowdVoice> observe(CityMood mood) {
    int approval = mood.approval();
    Optional<CrowdVoice> voice = Optional.empty();
    if (!started) {
      startFrom(approval);
    }
    if (mayCheer && approval > CHEERING_ABOVE) {
      mayCheer = false;
      voice = Optional.of(CrowdVoice.CHEER);
    } else if (mayBoo && approval < BOOING_BELOW) {
      mayBoo = false;
      voice = Optional.of(CrowdVoice.BOO);
    }
    mayCheer |= approval <= CHEERING_ABOVE - WAY_BACK;
    mayBoo |= approval >= BOOING_BELOW + WAY_BACK;
    return voice.filter(any -> passesPause(mood.week()));
  }

  /** An approval that is beyond a threshold from the start is no news. */
  private void startFrom(int approval) {
    started = true;
    mayCheer = approval <= CHEERING_ABOVE;
    mayBoo = approval >= BOOING_BELOW;
  }

  private boolean passesPause(int week) {
    if (week - heardAt < WEEKS_APART) {
      return false;
    }
    heardAt = week;
    return true;
  }

  /** Another city is watched now. */
  void forget() {
    started = false;
    heardAt = NEVER;
  }
}
