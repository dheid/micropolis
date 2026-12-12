package micropolisj.playtest;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import micropolisj.engine.event.MicropolisMessage;

/** What can end a step command early, so that large steps stay safe. */
enum StopReason {
  DISASTER,
  BUDGET,
  WARNING,
  FUNDS,
  MILESTONE;

  private static final Set<MicropolisMessage> DISASTERS =
      EnumSet.of(
          MicropolisMessage.FIRE_REPORT,
          MicropolisMessage.MONSTER_REPORT,
          MicropolisMessage.TORNADO_REPORT,
          MicropolisMessage.EARTHQUAKE_REPORT,
          MicropolisMessage.PLANECRASH_REPORT,
          MicropolisMessage.SHIPWRECK_REPORT,
          MicropolisMessage.TRAIN_CRASH_REPORT,
          MicropolisMessage.COPTER_CRASH_REPORT,
          MicropolisMessage.FIREBOMBING_REPORT,
          MicropolisMessage.EXPLOSION_REPORT,
          MicropolisMessage.FLOOD_REPORT,
          MicropolisMessage.MELTDOWN_REPORT,
          MicropolisMessage.RIOTING_REPORT);
  private static final Set<MicropolisMessage> MONEY_TROUBLES =
      EnumSet.of(MicropolisMessage.OUT_OF_FUNDS_REPORT, MicropolisMessage.INSUFFICIENT_FUNDS);
  private static final Set<MicropolisMessage> MILESTONES =
      EnumSet.of(
          MicropolisMessage.POP_2K_REACHED,
          MicropolisMessage.POP_10K_REACHED,
          MicropolisMessage.POP_50K_REACHED,
          MicropolisMessage.POP_100K_REACHED,
          MicropolisMessage.POP_500K_REACHED);

  /** The kind of event a message of the city stands for; everything else is a warning. */
  static StopReason kindOf(MicropolisMessage message) {
    if (DISASTERS.contains(message)) {
      return DISASTER;
    }
    if (MONEY_TROUBLES.contains(message)) {
      return FUNDS;
    }
    return MILESTONES.contains(message) ? MILESTONE : WARNING;
  }

  String word() {
    return this.name().toLowerCase(Locale.ROOT);
  }
}
