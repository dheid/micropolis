package micropolisj.presentation.client.music;

import micropolisj.presentation.client.maplook.light.DayPhase;

/**
 * What the choice of a piece looks at: which pieces play at all and, for those of the modern mode,
 * the class of the city, from 0 (village), whether anyone lives there, and the time of day that the
 * map shows. For the others, the rest says nothing.
 */
record MusicSituation(int cityClass, boolean inhabited, DayPhase phase, Soundtrack soundtrack) {

  /** A city with the music of the modern mode. */
  MusicSituation(int cityClass, boolean inhabited, DayPhase phase) {
    this(cityClass, inhabited, phase, Soundtrack.MODERN);
  }

  /** The same situation for every city, so that a change of the city changes no plan. */
  static MusicSituation whereverIs(Soundtrack soundtrack) {
    return new MusicSituation(0, /* inhabited= */ false, DayPhase.DAY, soundtrack);
  }
}
