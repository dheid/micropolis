package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Getter;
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
  private final SoundRepeats repeats;

  // tells whether an action of the player was heard by itself (InterfaceSounds)
  @Getter(AccessLevel.PACKAGE)
  private int playedCount;

  public void play(Sound sound, CityLocation location) {
    // the fog horn of ships would be annoying if it came from everywhere
    if (sound == Sound.HONKHONK_LOW && !onScreen.test(location)) {
      return;
    }
    SoundFiles.named(sound).ifPresent(named -> play(named, location));
  }

  /**
   * Plays the sound of that name, heard from that place on the map, or from the middle without one.
   * It is silent while the sounds are off, if neither sound set has a file of it, out of earshot
   * and right after itself.
   *
   * @return whether the player hears it, which also takes a volume above zero
   */
  boolean play(NamedSound sound, @Nullable CityLocation location) {
    SoundSet set = choices.set().get();
    return emit(sound, set, location, () -> repeats.fileToPlay(sound, set));
  }

  /** The same for one step of a sound whose variants are steps, which do not take turns. */
  void playStep(NamedSound sound, int step, CityLocation location) {
    SoundSet set = choices.set().get();
    emit(sound, set, location, () -> repeats.fileOfStep(sound, set, step));
  }

  /** The same for a sound of the modern mode that is not about the played city. */
  void playModern(NamedSound sound) {
    SoundSet set = SoundSet.modern();
    emit(sound, set, /* location= */ null, () -> repeats.fileToPlay(sound, set));
  }

  // the file is chosen last, so that only a sound that is heard takes a turn
  private boolean emit(
      NamedSound sound,
      SoundSet set,
      @Nullable CityLocation location,
      Supplier<Optional<URL>> fileToPlay) {
    if (!choices.enabled().getAsBoolean()) {
      return false;
    }
    SoundPlacement placement =
        location == null
            ? SoundPlacement.CENTRED
            : stage.placementOf(location, sound.family(), set);
    // a sound out of earshot must not keep the same one nearby from being heard
    if (placement.level() <= 0) {
      return false;
    }
    int volume = choices.volume().getAsInt();
    Optional<URL> chosen = fileToPlay.get();
    chosen.ifPresent(file -> {
      playedCount++;
      output.play(cue(file, sound, volume, placement));
    });
    return chosen.isPresent() && volume > 0;
  }

  /** Whether the set of the played city, or the classic one in its place, has a file of it. */
  boolean isAvailable(NamedSound sound) {
    return repeats.hasFile(sound, choices.set().get());
  }

  /**
   * Plays the spoken name of a tool the player has just selected; no tool is silent. The player can
   * switch these off without silencing the other sounds.
   */
  public void playTool(@Nullable MicropolisTool tool) {
    if (tool != null && choices.toolSoundsEnabled().getAsBoolean()) {
      ToolSoundFiles.named(tool).ifPresent(name -> play(name, null));
    }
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
            repeats
                .sample(sound, choices.set().get())
                .ifPresent(file -> output.play(cue(file, sound, volume, SoundPlacement.CENTRED))));
  }

  /** Silences the sounds that are playing. */
  public void stopAll() {
    output.stopAll();
  }
}
