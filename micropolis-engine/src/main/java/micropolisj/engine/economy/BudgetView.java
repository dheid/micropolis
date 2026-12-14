package micropolisj.engine.economy;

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
}
