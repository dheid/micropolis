package micropolisj.presentation.client.history;

import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** What tells two moments of a city apart, as the player reads it. */
public record MomentFacts(String date, String population, String funds) {

  static MomentFacts reading(int cityTime, int population, int funds) {
    return new MomentFacts(
        GameFormats.date(cityTime), LocalizedNumbers.number(population), GameFormats.funds(funds));
  }
}
