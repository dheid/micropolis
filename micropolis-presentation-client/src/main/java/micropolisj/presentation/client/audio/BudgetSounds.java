package micropolisj.presentation.client.audio;

import java.util.List;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.statistics.FinancialHistory;

/**
 * What a tax year sounds like when it closes: its income against its spending, as the budget window
 * lists the year. Only the modern set has the files, so the classic mode stays as it was.
 *
 * <p>A year counts as closed if it entered the books between {@link #stepping} and {@link
 * #stepped}, so that another city or an earlier moment with other books is not taken for a new
 * year.
 */
@RequiredArgsConstructor
public final class BudgetSounds {
  private static final NamedSound SURPLUS = new NamedSound("budget-surplus", SoundFamily.NEWS);
  private static final NamedSound DEFICIT = new NamedSound("budget-deficit", SoundFamily.NEWS);

  private final CitySounds sounds;
  private final Supplier<BudgetControl> budget;
  private int closedYears;

  /** The simulation is about to take its next steps. */
  public void stepping() {
    closedYears = budget.get().getHistory().size();
  }

  /** The steps are taken: plays the sound of a year that closed in them. */
  public void stepped() {
    List<FinancialHistory> years = budget.get().getHistory();
    if (years.size() > closedYears) {
      FinancialHistory year = years.getFirst();
      boolean covered = year.getTaxIncome() >= year.getOperatingExpenses();
      sounds.play(covered ? SURPLUS : DEFICIT, /* location= */ null);
    }
  }
}
