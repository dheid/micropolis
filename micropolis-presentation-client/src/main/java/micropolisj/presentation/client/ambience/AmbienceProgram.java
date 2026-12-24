package micropolisj.presentation.client.ambience;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.AmbientLoop;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.view.MapSource;

/** Turns what the view shows into what is heard. */
@RequiredArgsConstructor
final class AmbienceProgram {
  /** How long the loops take to their new levels, so that scrolling mixes them softly. */
  static final Duration FADE = Duration.ofSeconds(1);

  /** The whole ambience is 3 dB softer while the map shows the night. */
  private static final float NIGHT_LEVEL = 0.7f;

  private final AmbienceOutput output;
  private final AmbienceFiles files;
  private final SingleSounds singles;
  private final CarPasses cars;
  private final List<AmbienceSource> sources;
  private final ViewSurvey survey = new ViewSurvey();
  private final LoudnessBudget budget = new LoudnessBudget();

  /** Looks at the view and lets be heard what is in it, {@code millis} after the last time. */
  void look(MapSource map, CityRect view, ZoomRange zoom, boolean dark, int millis) {
    survey.count(map.tiles(), view);
    boolean bare = WholeCity.isBare(survey);
    if (survey.isEmpty() || (bare && ViewSurvey.isBlank(map.tiles()))) {
      output.playLoops(List.of(), FADE);
      return;
    }
    float light = dark ? NIGHT_LEVEL : 1;
    // over empty land and water silence is what makes a busy district stand out
    singles.advance(millis, bare ? 0 : zoom.getSingles() * light, zoom);
    cars.advance(millis, light);
    AmbienceMix mix = new AmbienceMix(singles, cars);
    AmbienceMoment moment = new AmbienceMoment(map, survey, zoom, dark);
    sources.forEach(source -> source.addTo(mix, moment));
    Map<String, Float> levels = audible(mix.getLoops());
    output.playLoops(
        toLoops(
            bare ? budget.shareQuietly(levels) : budget.share(levels, zoom.getMaxLoops()), light),
        FADE);
  }

  /** Without the loops that have no file, so that they take no place from another. */
  private Map<String, Float> audible(Map<String, Float> loops) {
    return loops.entrySet().stream()
        .filter(loop -> files.loop(loop.getKey()).isPresent())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }

  private List<AmbientLoop> toLoops(Map<String, Float> levels, float light) {
    return levels.entrySet().stream()
        .map(loop ->
            files.loop(loop.getKey()).map(file -> new AmbientLoop(file, loop.getValue() * light)))
        .flatMap(Optional::stream)
        .toList();
  }
}
