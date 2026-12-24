package micropolisj.subsystem.audio;

import micropolisj.subsystem.audio.sample.PcmSource;
import micropolisj.subsystem.audio.sample.Ramp;

/** One file of a piece and the level it is played at. */
record Layer(LookAhead audio, Ramp level) {

  Layer(PcmSource source, int ahead) {
    this(new LookAhead(source, ahead), new Ramp(1));
  }
}
