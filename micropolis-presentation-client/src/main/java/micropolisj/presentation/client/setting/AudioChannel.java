package micropolisj.presentation.client.setting;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** What the player hears of the game, each switched on its own. */
public enum AudioChannel {
  SOUND,
  /** All music, whatever the mode of the city. */
  MUSIC,
  /** The music behind a city in the classic mode, heard only while the music is on. */
  CLASSIC_MODE_MUSIC;

  /** The channels that are switched on in these options, each on its own. */
  public static Set<AudioChannel> switchedOnIn(GameOptions options) {
    return Arrays.stream(values())
        .filter(channel -> channel.isOn(options))
        .collect(Collectors.toUnmodifiableSet());
  }

  private boolean isOn(GameOptions options) {
    return switch (this) {
      case SOUND -> options.sound();
      case MUSIC -> options.music();
      case CLASSIC_MODE_MUSIC -> options.classicModeMusic();
    };
  }
}
