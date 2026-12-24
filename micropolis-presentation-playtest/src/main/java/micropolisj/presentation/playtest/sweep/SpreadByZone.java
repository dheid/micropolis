package micropolisj.presentation.playtest.sweep;

import java.util.List;
import micropolisj.presentation.playtest.answer.ByZone;

/** The spread of a number that each kind of zone has. */
public record SpreadByZone(Spread residential, Spread commercial, Spread industrial) {

  static SpreadByZone over(List<ByZone> values) {
    return new SpreadByZone(
        Spread.over(values.stream().map(ByZone::residential).toList()),
        Spread.over(values.stream().map(ByZone::commercial).toList()),
        Spread.over(values.stream().map(ByZone::industrial).toList()));
  }
}
