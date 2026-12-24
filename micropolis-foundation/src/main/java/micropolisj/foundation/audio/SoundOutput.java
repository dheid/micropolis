package micropolisj.foundation.audio;

/** Where sounds are played, so that tests can listen without an audio device. */
public interface SoundOutput {
  /** Plays the sound, unless too many more important ones are playing. */
  void play(SoundCue cue);

  /** Silences whatever is playing. */
  void stopAll();
}
