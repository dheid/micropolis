package micropolisj.presentation.client.audio;

import java.time.Duration;
import java.time.InstantSource;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/**
 * What the reports of the city sound like: in the modern mode each message has the sound of its
 * tone, the news from the middle, and each disaster a sound of its own from where it happens. The
 * classic set has none of these files, so the classic mode stays as it was.
 *
 * <p>Where the sound of a disaster stands for explosions that the engine asks for, these are left
 * out. The engine asks for some before it sends the report, so explosions wait until the event loop
 * turns.
 *
 * <p>The milestones of the population and the end of a scenario are musical signals, which the
 * music makes room for. While one plays, another one and the sound of a reached goal are held back,
 * which does not count as heard, so that they are heard the next time.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class MessageSounds {
  /**
   * Messages without an entry are silent: those that refuse what the player just asked for, and
   * those of what is heard anyway, because the engine asks for a sound at the same time (monster,
   * explosion, heavy traffic).
   */
  private static final Map<MicropolisMessage, MessageSignal> SIGNALS =
      new EnumMap<>(MicropolisMessage.class);

  static {
    signal(
        MessageSignal.GOOD,
        EnumSet.of(
            MicropolisMessage.CRIME_SOLVED,
            MicropolisMessage.CRIME_SOLVED_BY_POLICE,
            MicropolisMessage.POLLUTION_SOLVED,
            MicropolisMessage.HOUSING_SOLVED,
            MicropolisMessage.HOUSING_SOLVED_BY_HOMES,
            MicropolisMessage.TAXES_SOLVED,
            MicropolisMessage.TAXES_SOLVED_BY_TAX_CUT,
            MicropolisMessage.TRAFFIC_SOLVED,
            MicropolisMessage.TRAFFIC_SOLVED_BY_RAIL,
            MicropolisMessage.UNEMPLOYMENT_SOLVED,
            MicropolisMessage.UNEMPLOYMENT_SOLVED_BY_JOBS,
            MicropolisMessage.FIRE_SOLVED,
            MicropolisMessage.FIRE_SOLVED_BY_FIRE_DEPARTMENT));
    signal(
        MessageSignal.WISH,
        EnumSet.of(
            MicropolisMessage.NEED_RES,
            MicropolisMessage.NEED_COM,
            MicropolisMessage.NEED_IND,
            MicropolisMessage.NEED_ROADS,
            MicropolisMessage.NEED_RAILS,
            MicropolisMessage.NEED_STATIONS,
            MicropolisMessage.NEED_POWER,
            MicropolisMessage.NEED_STADIUM,
            MicropolisMessage.NEED_SEAPORT,
            MicropolisMessage.NEED_AIRPORT,
            MicropolisMessage.NEED_FIRESTATION,
            MicropolisMessage.NEED_POLICE,
            MicropolisMessage.NEED_PARKS));
    signal(
        MessageSignal.WARNING,
        EnumSet.of(
            MicropolisMessage.HIGH_POLLUTION,
            MicropolisMessage.HIGH_CRIME,
            MicropolisMessage.HIGH_TRAFFIC,
            MicropolisMessage.HIGH_TAXES,
            MicropolisMessage.HIGH_UNEMPLOYMENT,
            MicropolisMessage.CRIME_RISING,
            MicropolisMessage.POLLUTION_RISING,
            MicropolisMessage.LAND_VALUE_DECLINING,
            MicropolisMessage.ROADS_NEED_FUNDING,
            MicropolisMessage.FIRE_NEED_FUNDING,
            MicropolisMessage.POLICE_NEED_FUNDING,
            MicropolisMessage.POPULATION_DROP,
            MicropolisMessage.POPULATION_DROP_BLACKOUT,
            MicropolisMessage.POPULATION_DROP_JOBS,
            MicropolisMessage.POPULATION_DROP_POLLUTION,
            MicropolisMessage.POPULATION_DROP_CRIME,
            MicropolisMessage.POPULATION_DROP_TRAFFIC,
            MicropolisMessage.POPULATION_DROP_TAXES,
            MicropolisMessage.BROWNOUTS_REPORT,
            MicropolisMessage.POWER_RESERVE_LOW,
            MicropolisMessage.FUNDS_RUNNING_LOW));
    signal(
        MessageSignal.URGENT,
        EnumSet.of(
            MicropolisMessage.BLACKOUTS,
            MicropolisMessage.ZONES_LOST_POWER,
            MicropolisMessage.OUT_OF_FUNDS_REPORT));
    signal(MessageSignal.GOAL, EnumSet.of(MicropolisMessage.GOAL_REACHED));
    signal(MessageSignal.SCENARIO_WON, EnumSet.of(MicropolisMessage.SCENARIO_WON));
    signal(MessageSignal.SCENARIO_LOST, EnumSet.of(MicropolisMessage.SCENARIO_LOST));
    signal(
        MessageSignal.MILESTONE,
        EnumSet.of(
            MicropolisMessage.POP_2K_REACHED,
            MicropolisMessage.POP_10K_REACHED,
            MicropolisMessage.POP_50K_REACHED,
            MicropolisMessage.POP_100K_REACHED,
            MicropolisMessage.POP_500K_REACHED));
    signal(MessageSignal.DISASTER_FIRE, EnumSet.of(MicropolisMessage.FIRE_REPORT));
    signal(MessageSignal.DISASTER_FLOOD, EnumSet.of(MicropolisMessage.FLOOD_REPORT));
    signal(MessageSignal.DISASTER_TORNADO, EnumSet.of(MicropolisMessage.TORNADO_REPORT));
    signal(MessageSignal.DISASTER_EARTHQUAKE, EnumSet.of(MicropolisMessage.EARTHQUAKE_REPORT));
    signal(MessageSignal.DISASTER_MELTDOWN, EnumSet.of(MicropolisMessage.MELTDOWN_REPORT));
    signal(
        MessageSignal.DISASTER_CRASH,
        EnumSet.of(
            MicropolisMessage.PLANECRASH_REPORT,
            MicropolisMessage.SHIPWRECK_REPORT,
            MicropolisMessage.TRAIN_CRASH_REPORT,
            MicropolisMessage.COPTER_CRASH_REPORT));
    signal(MessageSignal.DISASTER_RIOT, EnumSet.of(MicropolisMessage.RIOTING_REPORT));
  }

  private static final Set<Sound> EXPLOSIONS =
      EnumSet.of(Sound.EXPLOSION_LOW, Sound.EXPLOSION_HIGH);

  private final CitySounds sounds;
  private final Executor later;
  private final MusicalSignals signals;
  private final MessageRepeats repeats = new MessageRepeats();
  private final DisasterCover cover = new DisasterCover();

  /**
   * The sounds of the news in the game.
   *
   * @param later runs a task once the event loop turns
   * @param musicLowering lowers the music for so long below a musical signal
   */
  public static MessageSounds forGame(
      CitySounds sounds, Executor later, Consumer<Duration> musicLowering) {
    return new MessageSounds(
        sounds, later, new MusicalSignals(musicLowering, InstantSource.system()));
  }

  /** The city reports news at {@code cityTime}, about {@code location} if it has a place. */
  public void received(MicropolisMessage message, @Nullable CityLocation location, int cityTime) {
    MessageSignal signal = SIGNALS.get(message);
    // only a sound that can be heard counts as heard
    if (signal != null
        && sounds.isAvailable(signal.sound())
        && signals.hasRoomFor(signal)
        && repeats.letsThrough(message, signal, cityTime)) {
      if (sounds.play(signal.sound(), signal.placeOf(location))) {
        signals.started(signal);
      }
      if (location != null && signal.standsForExplosions()) {
        cover.cover(location, cityTime);
      }
    }
  }

  /** The engine asks for a sound at {@code cityTime}. */
  public void engineSound(Sound sound, CityLocation location, int cityTime) {
    if (EXPLOSIONS.contains(sound)) {
      later.execute(() -> {
        if (!cover.covers(location, cityTime)) {
          sounds.play(sound, location);
        }
      });
    } else {
      sounds.play(sound, location);
    }
  }

  /** Another city is played now, or an earlier moment of this one. */
  public void cityReplaced() {
    repeats.forget();
    cover.forget();
  }

  private static void signal(MessageSignal signal, Set<MicropolisMessage> messages) {
    messages.forEach(message -> SIGNALS.put(message, signal));
  }
}
