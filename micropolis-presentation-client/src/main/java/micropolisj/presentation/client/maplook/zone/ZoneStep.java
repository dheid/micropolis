package micropolisj.presentation.client.maplook.zone;

/** What the change of a tile means for a zone in view, as {@link GrowthWatch} sees it. */
public enum ZoneStep {
  /** Nothing a zone would be answered for. */
  SAME,

  /** A denser building, though one as dense has stood here before. */
  GREW,

  /** A denser building than this zone has had since the city was opened. */
  GREW_HIGHER,

  /** A sparser building. */
  DECLINED
}
