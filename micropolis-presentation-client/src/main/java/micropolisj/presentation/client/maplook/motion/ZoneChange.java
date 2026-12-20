package micropolisj.presentation.client.maplook.motion;

/** What happened to a zone when the tile of its center changed. */
public enum ZoneChange {
  /** The zone grew to a higher density. */
  GREW,
  /** The zone declined to a lower density. */
  DECLINED,
  /** Nothing the player would notice: the same density, another kind of tile or no zone. */
  SAME
}
