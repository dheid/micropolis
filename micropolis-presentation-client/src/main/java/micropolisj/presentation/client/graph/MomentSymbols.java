package micropolisj.presentation.client.graph;

import java.util.ArrayList;
import java.util.List;

/** Places the symbols of the moments above a plot. */
public final class MomentSymbols {

  private MomentSymbols() {}

  /**
   * A symbol {@code width} pixels wide over each of the moments, which come oldest first, kept
   * inside {@code area}. A moment closer than that to the symbol before it shares it, and the
   * symbol shows the most important sort of the group.
   */
  public static List<MomentSymbol> over(List<GraphMoment> moments, PlotArea area, double width) {
    List<MomentSymbol> symbols = new ArrayList<>();
    double leftmost = area.left() + width / 2;
    double rightmost = Math.max(leftmost, area.right() - width / 2);
    for (GraphMoment moment : moments) {
      double x = Math.clamp(area.xBetween(moment.step()), leftmost, rightmost);
      if (symbols.isEmpty() || x - symbols.getLast().x() >= width) {
        symbols.add(symbol(moment.sort(), x));
      } else if (moment.sort().compareTo(symbols.getLast().sort()) < 0) {
        symbols.set(symbols.size() - 1, symbol(moment.sort(), symbols.getLast().x()));
      }
    }
    return List.copyOf(symbols);
  }

  private static MomentSymbol symbol(MomentSort sort, double x) {
    return new MomentSymbol(sort, x);
  }
}
