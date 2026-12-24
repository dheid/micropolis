package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.Optional;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.setting.GameOptions;
import org.jspecify.annotations.Nullable;

/** Chooses which of the sounds of the city the player gets to hear. */
@RequiredArgsConstructor
public final class CitySounds {
  private final SoundOutput output;
  private final SoundChoices choices;
  private final Predicate<CityLocation> onScreen;
  private final SoundStage stage;
  private final SoundPacing pacing;

  public void play(Sound sound, CityLocation location) {
    if (!choices.enabled().getAsBoolean()) {
      return;
    }
    // the fog horn of ships would be annoying if it came from everywhere
    if (sound == Sound.HONKHONK_LOW && !onScreen.test(location)) {
      return;
    }
    SoundFiles.named(sound)
        .ifPresent(named ->
            playPaced(named, stage.placementOf(location, named.family(), choices.set().get())));
  }

  /**
   * Plays the spoken name of a tool the player has just selected; no tool is silent. The player can
   * switch these off without silencing the other sounds.
   */
  public void playTool(@Nullable MicropolisTool tool) {
    if (tool != null
        && choices.enabled().getAsBoolean()
        && choices.toolSoundsEnabled().getAsBoolean()) {
      ToolSoundFiles.named(tool).ifPresent(name -> playPaced(name, SoundPlacement.CENTRED));
    }
  }

  private void playPaced(NamedSound sound, SoundPlacement placement) {
    // a sound out of earshot must not keep the same one nearby from being heard
    if (placement.level() <= 0) {
      return;
    }
    fileOf(sound)
        .ifPresent(file -> {
          if (pacing.letsThrough(sound)) {
            output.play(cue(file, sound, choices.volume().getAsInt(), placement));
          }
        });
  }

  private Optional<URL> fileOf(NamedSound sound) {
    return choices.set().get().find(sound.name());
  }

  private static SoundCue cue(URL file, NamedSound sound, int volume, SoundPlacement placement) {
    float level = (float) volume / GameOptions.MAX_EFFECTS_VOLUME;
    return new SoundCue(file, sound.family(), level, placement);
  }

  /** Lets the player hear the building sound at the volume that is being chosen. */
  public void playSample(int volume) {
    // neither the switch nor the pacing: the player asks for it while choosing, before saving
    SoundFiles.named(Sound.BUILD)
        .ifPresent(sound ->
            fileOf(sound)
                .ifPresent(file -> output.play(cue(file, sound, volume, SoundPlacement.CENTRED))));
  }

  /** Silences the sounds that are playing. */
  public void stopAll() {
    output.stopAll();
  }
}
