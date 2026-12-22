package micropolisj.gameplay.statistics;

/** Read access to the statistics of the past of a city. */
public interface HistoryView {

  /** The time of the latest entry. */
  int getCityTime();

  int[] getRes();

  int[] getCom();

  int[] getInd();

  int[] getMoney();

  int[] getCrime();

  int[] getPollution();

  int[] getTraffic();
}
