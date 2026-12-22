package micropolisj.gameplay.evaluation;

/**
 * A shortcoming that lowers the score of a city besides the problems the citizens name, in the
 * order of the calculation. Checkpoints keep the place of the constant, so new ones go to the end.
 */
public enum ScoreLoss {
  /** Nothing that is worth telling the mayor. */
  NONE,
  MISSING_STADIUM,
  MISSING_AIRPORT,
  MISSING_SEAPORT,
  UNDERFUNDED_ROADS,
  UNDERFUNDED_POLICE,
  UNDERFUNDED_FIRE_DEPARTMENT,
  LOW_RESIDENTIAL_DEMAND,
  LOW_COMMERCIAL_DEMAND,
  LOW_INDUSTRIAL_DEMAND,
  SHRINKING_POPULATION,
  FIRES,
  TAXES,
  UNPOWERED_ZONES
}
