package micropolisj.gameplay.statistics;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** Time series of the city statistics shown in the graphs. */
public class History implements HistoryView {

  /** The important moments of the city, which belong to its history. */
  @Getter private final Chronicle chronicle = new Chronicle();

  /**
   * The short-term history gets an entry at every census, every four weeks ({@code CENSUSRATE}).
   */
  public static final int WEEKS_PER_CENSUS = 4;

  @Getter private final int[] res = new int[240];

  @Getter private final int[] com = new int[240];

  @Getter private final int[] ind = new int[240];

  @Getter private final int[] money = new int[240];

  @Getter private final int[] pollution = new int[240];

  @Getter private final int[] crime = new int[240];

  @Getter private final int[] traffic = new int[240];

  /** The share of the power capacity in use in percent, 0 to 100. */
  @Getter private final int[] power = new int[240];

  @Getter @Setter private int cityTime;

  @Override
  public List<ChronicleEntry> getChronicleEntries() {
    return chronicle.getEntries();
  }
}
