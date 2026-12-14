package micropolisj.engine.statistics;

import lombok.Getter;
import lombok.Setter;

/** Time series of the city statistics shown in the graphs. */
public class History implements HistoryView {
  @Getter private final int[] res = new int[240];

  @Getter private final int[] com = new int[240];

  @Getter private final int[] ind = new int[240];

  @Getter private final int[] money = new int[240];

  @Getter private final int[] pollution = new int[240];

  @Getter private final int[] crime = new int[240];

  @Getter @Setter private int cityTime;
}
