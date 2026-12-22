package micropolisj.gameplay.census;

import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.PORT;
import static micropolisj.foundation.map.TileConstants.STADIUM;

import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.SimulationClock;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.TaxCollector;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.Chronicle;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.statistics.History;
import org.jspecify.annotations.Nullable;

/**
 * Writes the chronicle of a city from what the city reports anyway: its messages and, at every
 * census, the buildings it counted and the cash flow of the budget. It changes nothing in the
 * simulation.
 */
@RequiredArgsConstructor
public final class ChronicleRecorder implements CityListener {

  private final Chronicle chronicle;
  private final CensusView census;
  private final SimulationClock clock;
  private final CityBudget budget;
  private final CitySettings settings;

  /**
   * Marks everything that a city had before its chronicle was kept, as a city file of an older game
   * has none: its size and its special buildings are no news.
   */
  public static void takeStock(Chronicle chronicle, CityMap map, int cityClass) {
    chronicle.markPast(ChronicleEvent.FOUNDED);
    Arrays.stream(ChronicleEvent.values())
        .filter(event -> event.getCitizens() > 0)
        .limit(cityClass)
        .forEach(chronicle::markPast);
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        switch (map.getTile(x, y)) {
          case PORT -> chronicle.markPast(ChronicleEvent.FIRST_SEAPORT);
          case AIRPORT -> chronicle.markPast(ChronicleEvent.FIRST_AIRPORT);
          case STADIUM, FULLSTADIUM -> chronicle.markPast(ChronicleEvent.FIRST_STADIUM);
          default -> {
            // no other building is a moment of the chronicle
          }
        }
      }
    }
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    ChronicleEvent.ofMessage(message).ifPresent(this::enter);
  }

  @Override
  public void censusChanged() {
    // the first census of a new city
    if (clock.getCityTime() <= History.WEEKS_PER_CENSUS) {
      chronicle.enter(ChronicleEvent.FOUNDED, 0);
    }
    enterIfBuilt(CensusCounter.SEAPORT, ChronicleEvent.FIRST_SEAPORT);
    enterIfBuilt(CensusCounter.AIRPORT, ChronicleEvent.FIRST_AIRPORT);
    enterIfBuilt(CensusCounter.STADIUM, ChronicleEvent.FIRST_STADIUM);
    chronicle.noteCashFlow(budget.getTaxYear().cashFlow(), clock.getCityTime());
    if (clock.getCityTime() % TaxCollector.TAXFREQ == 0) {
      noteTaxRate();
    }
  }

  /**
   * Compares the tax rate once a year in the modern mode. The classic mode forgets it, so that
   * switching back compares nothing with a rate of long ago; the founding week is no year.
   */
  private void noteTaxRate() {
    if (settings.getOptions().mode() == GameMode.CLASSIC) {
      chronicle.forgetTaxRate();
    } else if (clock.getCityTime() > 0) {
      chronicle.noteTaxRate(budget.getCityTax(), clock.getCityTime());
    }
  }

  private void enterIfBuilt(CensusCounter counter, ChronicleEvent event) {
    if (census.get(counter) > 0) {
      enter(event);
    }
  }

  private void enter(ChronicleEvent event) {
    chronicle.enter(event, clock.getCityTime());
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // sounds are no moments
  }

  @Override
  public void fundsChanged() {
    // the yearly surplus is noted at the census
  }

  @Override
  public void optionsChanged() {
    // options are no moments
  }
}
