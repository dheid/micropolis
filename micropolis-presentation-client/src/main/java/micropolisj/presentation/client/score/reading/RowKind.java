package micropolisj.presentation.client.score.reading;

/** What a row of a shown list is. */
public enum RowKind {
  /** An entry of somebody else. */
  ENTRY,
  /** The result of the player, whether it is in the list or not. */
  OWN,
  /** Rows are left out here. */
  GAP
}
