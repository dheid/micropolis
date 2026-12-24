package micropolisj.gameplay.statistics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The important moments of a city, which the player can look back at. */
public final class Chronicle implements Checkpointed {

  /** The most moments a chronicle keeps, so that a city file stays small. */
  public static final int MAX_ENTRIES = 200;

  /** A repeating moment is recorded once in this time, so that no series of it fills the list. */
  private static final int WEEKS_BETWEEN_REPEATS = 48;

  private static final int NO_RATE = -1;

  private final List<ChronicleEntry> entries = new ArrayList<>();

  private final Set<ChronicleEvent> past = EnumSet.noneOf(ChronicleEvent.class);

  private boolean inDeficit;

  /** The tax rate of the year before, {@link #NO_RATE} before the first year. */
  private int taxRate = NO_RATE;

  /**
   * Puts a moment into the chronicle, unless it is a unique one that happened already or a
   * repeating one that was recorded within the last year. A full chronicle drops its oldest
   * repeating moment.
   */
  public void enter(ChronicleEvent event, int cityTime) {
    if (past.contains(event) || entries.stream().anyMatch(e -> blocks(e, event, cityTime))) {
      return;
    }
    entries.add(new ChronicleEntry(event, cityTime));
    if (entries.size() > MAX_ENTRIES) {
      // there are far fewer unique moments than entries, so a repeating one is always found
      entries.stream().filter(e -> !e.event().isUnique()).findFirst().ifPresent(entries::remove);
    }
  }

  private static boolean blocks(ChronicleEntry entry, ChronicleEvent event, int cityTime) {
    return entry.event() == event
        && (event.isUnique() || cityTime - entry.cityTime() < WEEKS_BETWEEN_REPEATS);
  }

  /** Remembers a unique moment that happened before, without an entry. */
  public void markPast(ChronicleEvent event) {
    past.add(event);
  }

  /** Whether a moment of this kind is in the chronicle or happened before it was kept. */
  public boolean hasHappened(ChronicleEvent event) {
    return past.contains(event) || entries.stream().anyMatch(entry -> entry.event() == event);
  }

  /** Records the surplus that ends a loss, from the cash flow of the last year. */
  public void noteCashFlow(int cashFlow, int cityTime) {
    if (cashFlow < 0) {
      inDeficit = true;
    } else if (cashFlow > 0 && inDeficit) {
      inDeficit = false;
      enter(ChronicleEvent.BUDGET_SURPLUS, cityTime);
    }
  }

  /** Records a change of the tax rate since the year before; call it once a year. */
  public void noteTaxRate(int rate, int cityTime) {
    if (taxRate != NO_RATE && rate != taxRate) {
      enter(rate > taxRate ? ChronicleEvent.TAXES_RAISED : ChronicleEvent.TAXES_LOWERED, cityTime);
    }
    taxRate = rate;
  }

  /** Forgets the rate of the year before. */
  public void forgetTaxRate() {
    taxRate = NO_RATE;
  }

  @Override
  public void sync(StateCursor state) {
    taxRate = state.sync(taxRate);
  }

  /** The moments, oldest first. */
  public List<ChronicleEntry> getEntries() {
    return List.copyOf(entries);
  }

  /** Everything this chronicle keeps, for a city file. */
  public ChronicleContent getContent() {
    return new ChronicleContent(entries, past, inDeficit);
  }

  /** Takes over the chronicle of another city. */
  public void restore(ChronicleContent content) {
    entries.clear();
    entries.addAll(content.entries());
    entries.sort(Comparator.comparingInt(ChronicleEntry::cityTime));
    past.clear();
    past.addAll(content.past());
    inDeficit = content.inDeficit();
  }
}
