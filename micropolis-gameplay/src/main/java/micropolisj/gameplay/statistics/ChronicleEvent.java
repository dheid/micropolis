package micropolisj.gameplay.statistics;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import lombok.Getter;
import micropolisj.gameplay.event.MicropolisMessage;

/**
 * A kind of important moment of a city. The code identifies it in city files, so it never changes
 * and is never used again for another kind.
 */
public enum ChronicleEvent {
  FOUNDED(1, /* unique= */ true),
  TOWN(2, 2_000),
  CITY(3, 10_000),
  CAPITAL(4, 50_000),
  METROPOLIS(5, 100_000),
  MEGALOPOLIS(6, 500_000),
  FIRST_SEAPORT(7, /* unique= */ true),
  FIRST_AIRPORT(8, /* unique= */ true),
  FIRST_STADIUM(9, /* unique= */ true),
  TORNADO(16, /* unique= */ false),
  EARTHQUAKE(17, /* unique= */ false),
  FLOOD(18, /* unique= */ false),
  MONSTER(19, /* unique= */ false),
  MELTDOWN(20, /* unique= */ false),
  FIRE(21, /* unique= */ false),
  BUDGET_SURPLUS(24, /* unique= */ false),
  TAXES_RAISED(40, /* unique= */ false),
  TAXES_LOWERED(41, /* unique= */ false),
  CRIME_SOLVED(32, /* unique= */ false),
  POLLUTION_SOLVED(33, /* unique= */ false),
  HOUSING_SOLVED(34, /* unique= */ false),
  TAXES_SOLVED(35, /* unique= */ false),
  TRAFFIC_SOLVED(36, /* unique= */ false),
  UNEMPLOYMENT_SOLVED(37, /* unique= */ false),
  FIRE_SOLVED(38, /* unique= */ false);

  private static final Map<MicropolisMessage, ChronicleEvent> BY_MESSAGE =
      Map.ofEntries(
          Map.entry(MicropolisMessage.POP_2K_REACHED, TOWN),
          Map.entry(MicropolisMessage.POP_10K_REACHED, CITY),
          Map.entry(MicropolisMessage.POP_50K_REACHED, CAPITAL),
          Map.entry(MicropolisMessage.POP_100K_REACHED, METROPOLIS),
          Map.entry(MicropolisMessage.POP_500K_REACHED, MEGALOPOLIS),
          Map.entry(MicropolisMessage.TORNADO_REPORT, TORNADO),
          Map.entry(MicropolisMessage.EARTHQUAKE_REPORT, EARTHQUAKE),
          Map.entry(MicropolisMessage.FLOOD_REPORT, FLOOD),
          Map.entry(MicropolisMessage.MONSTER_REPORT, MONSTER),
          Map.entry(MicropolisMessage.MELTDOWN_REPORT, MELTDOWN),
          Map.entry(MicropolisMessage.FIRE_REPORT, FIRE),
          Map.entry(MicropolisMessage.CRIME_SOLVED, CRIME_SOLVED),
          Map.entry(MicropolisMessage.CRIME_SOLVED_BY_POLICE, CRIME_SOLVED),
          Map.entry(MicropolisMessage.POLLUTION_SOLVED, POLLUTION_SOLVED),
          Map.entry(MicropolisMessage.HOUSING_SOLVED, HOUSING_SOLVED),
          Map.entry(MicropolisMessage.HOUSING_SOLVED_BY_HOMES, HOUSING_SOLVED),
          Map.entry(MicropolisMessage.TAXES_SOLVED, TAXES_SOLVED),
          Map.entry(MicropolisMessage.TAXES_SOLVED_BY_TAX_CUT, TAXES_SOLVED),
          Map.entry(MicropolisMessage.TRAFFIC_SOLVED, TRAFFIC_SOLVED),
          Map.entry(MicropolisMessage.TRAFFIC_SOLVED_BY_RAIL, TRAFFIC_SOLVED),
          Map.entry(MicropolisMessage.UNEMPLOYMENT_SOLVED, UNEMPLOYMENT_SOLVED),
          Map.entry(MicropolisMessage.UNEMPLOYMENT_SOLVED_BY_JOBS, UNEMPLOYMENT_SOLVED),
          Map.entry(MicropolisMessage.FIRE_SOLVED, FIRE_SOLVED),
          Map.entry(MicropolisMessage.FIRE_SOLVED_BY_FIRE_DEPARTMENT, FIRE_SOLVED));

  @Getter private final int code;

  /** Whether this happens only once in the life of a city. */
  @Getter private final boolean unique;

  /** The population of a milestone, 0 for every other moment. */
  @Getter private final int citizens;

  ChronicleEvent(int code, boolean unique) {
    this.code = code;
    this.unique = unique;
    citizens = 0;
  }

  ChronicleEvent(int code, int citizens) {
    this.code = code;
    unique = true;
    this.citizens = citizens;
  }

  /** The kind with the code of a city file; empty for one that only a newer game knows. */
  public static Optional<ChronicleEvent> ofCode(int code) {
    return Arrays.stream(values()).filter(event -> event.code == code).findFirst();
  }

  /** The moment that a message of the city tells of; empty for advice and other messages. */
  public static Optional<ChronicleEvent> ofMessage(MicropolisMessage message) {
    return Optional.ofNullable(BY_MESSAGE.get(message));
  }
}
