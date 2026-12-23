package micropolisj.presentation.client.audio;

import micropolisj.presentation.client.maplook.light.DayPhase;

/**
 * What the choice of a piece looks at: the class of the city, from 0 (village), whether anyone
 * lives there, and the time of day that the map shows; or that the start dialog is open, where the
 * rest says nothing.
 */
record MusicSituation(int cityClass, boolean inhabited, DayPhase phase, boolean startDialog) {
  static final MusicSituation START =
      new MusicSituation(0, /* inhabited= */ false, DayPhase.DAY, /* startDialog= */ true);

  MusicSituation(int cityClass, boolean inhabited, DayPhase phase) {
    this(cityClass, inhabited, phase, /* startDialog= */ false);
  }
}
