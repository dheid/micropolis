package micropolisj.presentation.client.evaluation;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.view.TripStatistics;
import micropolisj.presentation.client.text.LocalizedNumbers;

/**
 * The share of the trips that arrive as the evaluation of the modern mode shows it (#1275), with
 * its change against the year before. The census keeps both years, so this reads and remembers
 * nothing.
 */
@RequiredArgsConstructor
public final class TripShare {
  private static final double PERCENT_SCALE = 0.01;

  private final TripStatistics trips;
  private final BooleanSupplier modern;

  /** The share, empty in the classic mode and while no trip of a full year is known. */
  public Optional<String> getText() {
    OptionalInt share = visibleShare();
    return share.isEmpty()
        ? Optional.empty()
        : Optional.of(LocalizedNumbers.percent(PERCENT_SCALE * share.getAsInt()));
  }

  /** The change against the year before in percentage points, empty if either is missing. */
  public Optional<String> getChangeText() {
    OptionalInt share = visibleShare();
    OptionalInt before = trips.getArrivedPercentBefore();
    if (share.isEmpty() || before.isEmpty()) {
      return Optional.empty();
    }
    int change = share.getAsInt() - before.getAsInt();
    String number = LocalizedNumbers.number(change);
    return Optional.of(change > 0 ? "+" + number : number);
  }

  private OptionalInt visibleShare() {
    return modern.getAsBoolean() ? trips.getArrivedPercent() : OptionalInt.empty();
  }
}
