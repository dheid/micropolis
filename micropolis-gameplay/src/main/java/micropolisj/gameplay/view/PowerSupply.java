package micropolisj.gameplay.view;

/**
 * Read access to how much of the capacity of the power plants was in use at the last distribution
 * of the power.
 */
public interface PowerSupply {

  /** The tiles the power plants can supply. */
  int getPowerCapacity();

  /** The tiles of the capacity in use, never more than the capacity. */
  int getPowerUse();

  /**
   * The use from 0 to 100, 0 without a plant. When every grid lives on its own plants, this is the
   * share of the grid with the highest use.
   */
  int getPowerUsePercent();
}
