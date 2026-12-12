package micropolisj.playtest;

import java.util.Arrays;
import java.util.Locale;
import micropolisj.engine.Micropolis;
import micropolisj.engine.economy.BudgetNumbers;

/** Describes a city in as few words as possible. */
final class CityReport {
  private static final int WEEKS_PER_MONTH = 4;
  private static final int WEEKS_PER_YEAR = 48;
  private static final int FIRST_YEAR = 1900;

  private CityReport() {}

  static String status(Micropolis city) {
    int week = city.getCityTime();
    return String.format(
        Locale.ROOT,
        "week=%d date=%d-%02d level=%d funds=%d pop=%d res=%d com=%d ind=%d demand=%d,%d,%d"
            + " tax=%d score=%d unpowered=%d autobudget=%s autobulldoze=%s disasters=%s map=%08x",
        week,
        FIRST_YEAR + week / WEEKS_PER_YEAR,
        week % WEEKS_PER_YEAR / WEEKS_PER_MONTH + 1,
        city.getGameLevel(),
        city.getBudget().getTotalFunds(),
        city.getCityPopulation(),
        city.getResPop(),
        city.getComPop(),
        city.getIndPop(),
        city.getResValve(),
        city.getComValve(),
        city.getIndValve(),
        city.getCityTax(),
        city.getEvaluation().getCityScore(),
        city.getUnpoweredZoneCount(),
        onOff(city.isAutoBudget()),
        onOff(city.isAutoBulldoze()),
        onOff(!city.isNoDisasters()),
        Arrays.deepHashCode(city.getMap()));
  }

  static String budget(Micropolis city) {
    BudgetNumbers numbers = city.generateBudget();
    return String.format(
        Locale.ROOT,
        "tax=%d income=%d roadFunding=%d fireFunding=%d policeFunding=%d road=%d/%d fire=%d/%d"
            + " police=%d/%d",
        city.getCityTax(),
        numbers.getTaxIncome(),
        percent(city.getRoadPercent()),
        percent(city.getFirePercent()),
        percent(city.getPolicePercent()),
        numbers.getRoadFunded(),
        numbers.getRoadRequest(),
        numbers.getFireFunded(),
        numbers.getFireRequest(),
        numbers.getPoliceFunded(),
        numbers.getPoliceRequest());
  }

  private static long percent(double share) {
    return Math.round(share * 100);
  }

  private static String onOff(boolean on) {
    return on ? "on" : "off";
  }
}
