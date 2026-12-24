package micropolisj.presentation.playtest.sweep;

import java.util.List;
import micropolisj.presentation.playtest.forecast.Outlook;

/** The spread of each number of an {@link Outlook}, under the same names. */
public record OutlookSpread(
    Spread funds, Spread population, SpreadByZone demand, Spread score, Spread unpowered) {

  static OutlookSpread over(List<Outlook> outlooks) {
    return new OutlookSpread(
        Spread.over(outlooks.stream().map(Outlook::funds).toList()),
        Spread.over(outlooks.stream().map(Outlook::population).toList()),
        SpreadByZone.over(outlooks.stream().map(Outlook::demand).toList()),
        Spread.over(outlooks.stream().map(Outlook::score).toList()),
        Spread.over(outlooks.stream().map(Outlook::unpowered).toList()));
  }
}
