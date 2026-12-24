package micropolisj.presentation.window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.audio.CityMood;
import micropolisj.presentation.client.audio.CitySounds;
import micropolisj.presentation.client.audio.CrowdReactions;
import micropolisj.presentation.client.audio.SoundChoices;
import micropolisj.presentation.client.audio.SoundPacing;
import micropolisj.presentation.client.audio.SoundRepeats;
import micropolisj.presentation.client.audio.SoundSet;
import micropolisj.presentation.client.audio.SoundStage;
import micropolisj.presentation.client.audio.SoundVariants;

/** The crowd of a city with made up sound files, which notes what it plays. */
@Getter
final class RecordedCrowd {
  private final List<SoundCue> cues = new ArrayList<>();
  private final CrowdReactions reactions;

  RecordedCrowd(City city) {
    CitySounds sounds =
        new CitySounds(
            new SoundOutput() {
              @Override
              public void play(SoundCue cue) {
                cues.add(cue);
              }

              @Override
              public void stopAll() {
                cues.clear();
              }
            },
            new SoundChoices(() -> true, () -> true, () -> 80, SoundSet::modern),
            any -> true,
            new SoundStage(() -> new CityRect(0, 0, 40, 30)),
            new SoundRepeats(
                new SoundPacing(() -> 0),
                new SoundVariants((set, name) -> List.of(madeUp(name)), new Random(0))));
    reactions =
        new CrowdReactions(
            sounds, () -> CityMood.reading(city.getEvaluation(), 0, city.getBudget().getCityTax()));
  }

  private static URL madeUp(String name) {
    try {
      return URI.create("file:/" + name).toURL();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
