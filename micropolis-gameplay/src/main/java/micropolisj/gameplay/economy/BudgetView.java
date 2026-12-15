package micropolisj.gameplay.economy;

/** Read access to the tax rate and to how well the funded services work. */
public interface BudgetView {

  /** The tax rate the player chose, in percent. */
  int getCityTax();

  /** Condition of the roads and rails, up to 32. */
  int getRoadEffect();

  /** Strength of the police, up to 1000. */
  int getPoliceEffect();

  /** Strength of the fire department, up to 1000. */
  int getFireEffect();

  /** The money the city has. */
  int getTotalFunds();

  /** Net change of the funds in the last year. */
  int getCashFlow();

  /** The wanted funding of roads and rails, 1 is full. */
  double getRoadPercent();

  /** The wanted funding of the fire stations, 1 is full. */
  double getFirePercent();

  /** The wanted funding of the police stations, 1 is full. */
  double getPolicePercent();
}
