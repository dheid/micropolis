package micropolisj.presentation.client.audio;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * What building sounds like: in the modern mode each group of tools has a sound of its own, and a
 * stroke being drawn ticks. Until a group has its file, and in the classic mode, building sounds as
 * it did in the original.
 */
@RequiredArgsConstructor
public final class BuildSounds {
  private static final NamedSound DRAG_TICK = building("drag-tick");

  /** Tools without an entry keep the sound of the original. */
  private static final Map<MicropolisTool, NamedSound> NAMES = new EnumMap<>(MicropolisTool.class);

  static {
    name(building("bulldoze"), EnumSet.of(MicropolisTool.BULLDOZER));
    name(building("build-road"), EnumSet.of(MicropolisTool.ROADS, MicropolisTool.WIDE_ROADS));
    name(building("build-rail"), EnumSet.of(MicropolisTool.RAIL));
    name(building("build-wire"), EnumSet.of(MicropolisTool.WIRE));
    name(
        building("build-zone"),
        EnumSet.of(
            MicropolisTool.RESIDENTIAL, MicropolisTool.COMMERCIAL, MicropolisTool.INDUSTRIAL));
    name(building("build-park"), EnumSet.of(MicropolisTool.PARK, MicropolisTool.LARGE_PARK));
    name(
        building("build-building"),
        EnumSet.of(
            MicropolisTool.FIRE,
            MicropolisTool.POLICE,
            MicropolisTool.STADIUM,
            MicropolisTool.SEAPORT,
            MicropolisTool.POWERPLANT,
            MicropolisTool.NUCLEAR,
            MicropolisTool.WIND,
            MicropolisTool.SOLAR,
            MicropolisTool.MUSEUM,
            MicropolisTool.STAGE,
            MicropolisTool.TRAIN_STATION,
            MicropolisTool.CITY_HALL,
            MicropolisTool.LANDMARK,
            MicropolisTool.AIRPORT));
  }

  private final CitySounds sounds;

  /** A stroke of this tool that began at {@code location} has been built. */
  public void built(MicropolisTool tool, CityLocation location) {
    Optional.ofNullable(NAMES.get(tool))
        .filter(sounds::isAvailable)
        .ifPresentOrElse(
            own -> sounds.play(own, location), () -> sounds.play(originalSoundOf(tool), location));
  }

  /** The stroke being drawn has taken in more tiles; the pointer is at {@code at}. */
  public void dragged(CityLocation at) {
    sounds.play(DRAG_TICK, at);
  }

  private static Sound originalSoundOf(MicropolisTool tool) {
    return tool == MicropolisTool.BULLDOZER ? Sound.BULLDOZE : Sound.BUILD;
  }

  private static void name(NamedSound sound, Set<MicropolisTool> tools) {
    tools.forEach(tool -> NAMES.put(tool, sound));
  }

  private static NamedSound building(String name) {
    return new NamedSound(name, SoundFamily.BUILDING);
  }
}
