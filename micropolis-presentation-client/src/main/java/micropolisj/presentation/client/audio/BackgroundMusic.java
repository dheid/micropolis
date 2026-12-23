package micropolisj.presentation.client.audio;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.presentation.client.setting.GameOptions;

/**
 * The music behind the game, as the options of the player want it: it sets the volume of the output
 * and fades the music out when it is switched off. No piece is chosen here yet.
 */
@RequiredArgsConstructor
public final class BackgroundMusic implements AutoCloseable {
  private final MusicOutput output;

  private boolean playing;

  /** Takes over the choices of the player; heard at once. */
  public void apply(GameOptions options) {
    output.setVolume(amplitudeOf(options.musicVolume()));
    if (playing && !options.music()) {
      output.fadeOut(MusicOutput.SWITCH_OFF);
    }
    playing = options.music();
  }

  @Override
  public void close() {
    output.close();
  }

  // the ear hears amplitude roughly logarithmically: with the square of the setting, 60 is about
  // 9 dB below the loudest and sounds a bit more than half as loud (10 dB less sound half as loud),
  // where the setting itself would leave the upper half of the slider with little to hear
  private static double amplitudeOf(int volume) {
    double share = (double) volume / GameOptions.MAX_MUSIC_VOLUME;
    return share * share;
  }
}
