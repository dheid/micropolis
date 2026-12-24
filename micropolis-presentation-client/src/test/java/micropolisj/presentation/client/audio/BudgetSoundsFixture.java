package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.statistics.FinancialHistory;

/** The sounds of the budget with made up files of the modern set, unless a test brings its own. */
@Getter
class BudgetSoundsFixture {
  private final AtomicLong clock = new AtomicLong();
  private final List<SoundCue> cues = new ArrayList<>();
  private final AtomicReference<SoundSet> set = new AtomicReference<>(SoundSet.modern());
  private final AtomicReference<CityBudget> budget = new AtomicReference<>(new CityBudget());
  private final BudgetSounds sounds;

  BudgetSoundsFixture() {
    this(MessageSoundsFixture::madeUp);
  }

  BudgetSoundsFixture(BiFunction<SoundSet, String, List<URL>> files) {
    sounds =
        new BudgetSounds(
            new CitySounds(
                new SoundOutput() {
                  @Override
                  public void play(SoundCue cue) {
                    cues.add(cue);
                  }

                  @Override
                  public void stopAll() {
                    cues.clear();
                  }
                },
                new SoundChoices(() -> true, () -> true, () -> 80, set::get),
                any -> true,
                new SoundStage(() -> new CityRect(0, 0, 40, 30)),
                new SoundRepeats(
                    new SoundPacing(() -> clock.addAndGet(60_000)),
                    new SoundVariants(files, new Random(0)))),
            budget::get);
  }

  /** A year with this income and these expenses closes in the books. */
  void close(int taxIncome, int operatingExpenses) {
    FinancialHistory year = new FinancialHistory();
    year.setTaxIncome(taxIncome);
    year.setOperatingExpenses(operatingExpenses);
    budget.get().addToHistory(year);
  }

  /** The same within steps of the simulation. */
  void play(int taxIncome, int operatingExpenses) {
    sounds.stepping();
    close(taxIncome, operatingExpenses);
    sounds.stepped();
  }

  /** The files that were played, as folder and name. */
  List<String> played() {
    return cues.stream().map(cue -> cue.file().getPath().substring(1)).toList();
  }
}
