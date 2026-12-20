package micropolisj.presentation.client.update;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.PreferenceStore;

/**
 * The optional check for a newer release when the game starts (AGENTS.md section 8): it makes no
 * request unless the player opted in, at most one per day, and announces each version once. The
 * player is asked once whether to allow it.
 */
@RequiredArgsConstructor
public final class StartupUpdates {
  private static final String ASKED_KEY = "update_check_asked";
  private static final String CHECKED_DAY_KEY = "update_check_day";
  private static final String ANNOUNCED_KEY = "update_check_announced";

  private final PreferenceStore store;
  private final Clock clock;
  private final BooleanSupplier enabled;
  private final UpdateCheck check;

  /** Whether the player has not yet been asked to allow the check. */
  public boolean mustAsk() {
    return !store.getBoolean(ASKED_KEY, false);
  }

  /** Notes that the player answered the question, so that it is not asked again. */
  public void recordAnswer() {
    store.storeBoolean(ASKED_KEY, true);
  }

  /**
   * Asks GitHub if the player allowed it and the last check was not today; blocks, so not on the UI
   * thread. Returns the newer release unless it was announced before, and nothing when offline or
   * on any error.
   */
  public Optional<UpdateResult> newerReleaseIfDue() {
    String today = LocalDate.now(clock).toString();
    if (!enabled.getAsBoolean() || today.equals(store.get(CHECKED_DAY_KEY, ""))) {
      return Optional.empty();
    }
    store.store(CHECKED_DAY_KEY, today);
    UpdateResult result = check.run();
    if (result.status() != UpdateStatus.NEWER || result.version().equals(announced())) {
      return Optional.empty();
    }
    store.store(ANNOUNCED_KEY, result.version());
    return Optional.of(result);
  }

  private String announced() {
    return store.get(ANNOUNCED_KEY, "");
  }
}
