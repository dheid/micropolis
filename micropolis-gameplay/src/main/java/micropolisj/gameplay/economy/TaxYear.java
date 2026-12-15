package micropolisj.gameplay.economy;

/**
 * The running tax year of a budget: the taxes and expenses booked so far, which are settled at the
 * end of the year, the cash flow of the last year and the effects of the latest funding. A city
 * file keeps it, so that a city loaded in the middle of a year settles that year as the saved one.
 *
 * @param taxFund the taxes collected so far, in 1/{@link TaxCollector#TAXFREQ}'s
 * @param roadFundEscrow the road maintenance booked so far, negative
 * @param fireFundEscrow the fire station maintenance booked so far, negative
 * @param policeFundEscrow the police station maintenance booked so far, negative
 * @param cashFlow the net change of the funds in the last year
 * @param taxEffect the tax rate the demand reacts to
 * @param roadEffect the condition of the roads and rails
 * @param policeEffect the strength of the police
 * @param fireEffect the strength of the fire department
 */
public record TaxYear(
    int taxFund,
    int roadFundEscrow,
    int fireFundEscrow,
    int policeFundEscrow,
    int cashFlow,
    int taxEffect,
    int roadEffect,
    int policeEffect,
    int fireEffect) {

  /**
   * A year in which nothing was booked yet, with fully funded services, as the classic game starts
   * a loaded city.
   */
  public static TaxYear unbooked(int taxEffect) {
    return new TaxYear(
        0,
        0,
        0,
        0,
        0,
        taxEffect,
        CityBudget.FULL_ROAD_EFFECT,
        CityBudget.FULL_STATION_EFFECT,
        CityBudget.FULL_STATION_EFFECT);
  }
}
