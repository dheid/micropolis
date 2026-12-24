package micropolisj.presentation.client.audio;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.event.MicropolisMessage;

/**
 * What the news sound like: in the modern mode each message has the sound of its tone, from the
 * middle. The classic set has none of these files, so the classic mode stays as it was.
 */
@RequiredArgsConstructor
public final class MessageSounds {
  /**
   * Messages without an entry are silent: those that refuse what the player just asked for, and the
   * reports of disasters.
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
            MicropolisMessage.FIRE_SOLVED_BY_FIRE_DEPARTMENT,
            MicropolisMessage.SCENARIO_WON));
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
            MicropolisMessage.FUNDS_RUNNING_LOW,
            MicropolisMessage.HEAVY_TRAFFIC_REPORT,
            MicropolisMessage.SCENARIO_LOST));
    signal(
        MessageSignal.URGENT,
        EnumSet.of(
            MicropolisMessage.BLACKOUTS,
            MicropolisMessage.ZONES_LOST_POWER,
            MicropolisMessage.OUT_OF_FUNDS_REPORT));
    signal(
        MessageSignal.MILESTONE,
        EnumSet.of(
            MicropolisMessage.POP_2K_REACHED,
            MicropolisMessage.POP_10K_REACHED,
            MicropolisMessage.POP_50K_REACHED,
            MicropolisMessage.POP_100K_REACHED,
            MicropolisMessage.POP_500K_REACHED));
  }

  private final CitySounds sounds;
  private final MessageRepeats repeats = new MessageRepeats();

  /** The city reports news at {@code cityTime}. */
  public void received(MicropolisMessage message, int cityTime) {
    MessageSignal signal = SIGNALS.get(message);
    // only a sound that can be heard counts as heard
    if (signal != null
        && sounds.isAvailable(signal.sound())
        && repeats.letsThrough(message, signal, cityTime)) {
      sounds.play(signal.sound(), null);
    }
  }

  /** Another city is played now, or an earlier moment of this one. */
  public void cityReplaced() {
    repeats.forget();
  }

  private static void signal(MessageSignal signal, Set<MicropolisMessage> messages) {
    messages.forEach(message -> SIGNALS.put(message, signal));
  }
}
