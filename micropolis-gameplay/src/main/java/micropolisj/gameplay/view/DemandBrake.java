package micropolisj.gameplay.view;

/** The one thing that holds the demand for a kind of zone back. */
public enum DemandBrake {
  /** The demand is above 0, or nothing pulls it down. */
  NONE,
  /** Residents wait for a stadium. */
  MISSING_STADIUM,
  /** Commerce waits for an airport. */
  MISSING_AIRPORT,
  /** Industry waits for a seaport. */
  MISSING_SEAPORT,
  /** The residents find too few jobs. */
  FEW_JOBS,
  /** The commerce finds too few customers. */
  FEW_CUSTOMERS,
  /** The industry finds too few workers. */
  FEW_WORKERS,
  /** The taxes drive the demand down. */
  HIGH_TAXES,
  /** The demand is still low and already rising, so it is no brake. */
  RECOVERING
}
