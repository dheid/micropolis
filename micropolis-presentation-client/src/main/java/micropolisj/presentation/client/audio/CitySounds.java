package micropolisj.presentation.client.audio;

import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/** Chooses which of the sounds of the city the player gets to hear. */
@RequiredArgsConstructor
public final class CitySounds {
  private final SoundOutput output;
  private final SoundChoices choices;
  private final Predicate<CityLocation> onScreen;
  private final SoundPacing pacing;

  public void play(Sound sound, CityLocation location) {
    if (!choices.enabled().getAsBoolean()) {
      return;
    }
    // the fog horn of ships would be annoying if it came from everywhere
    if (sound == Sound.HONKHONK_LOW && !onScreen.test(location)) {
      return;
    }
    SoundFiles.named(sound).ifPresent(this::playPaced);
  }

  /**
   * Plays the spoken name of a tool the player has just selected; no tool is silent. The player can
   * switch these off without silencing the other sounds.
   */
  public void playTool(@Nullable MicropolisTool tool) {
    if (tool != null
        && choices.enabled().getAsBoolean()
        && choices.toolSoundsEnabled().getAsBoolean()) {
      ToolSoundFiles.named(tool).ifPresent(this::playPaced);
    }
  }

  private void playPaced(NamedSound sound) {
    choices
        .set()
        .get()
        .find(sound.name())
        .ifPresent(file -> {
          if (pacing.letsThrough(sound)) {
            output.play(new SoundCue(file, sound.family()));
          }
        });
  }

  /** Silences the sounds that are playing. */
  public void stopAll() {
    output.stopAll();
  }
}
