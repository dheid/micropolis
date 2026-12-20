package micropolisj.gameplay.statistics;

/**
 * One moment of the chronicle.
 *
 * @param cityTime the city time in weeks when it happened
 */
public record ChronicleEntry(ChronicleEvent event, int cityTime) {}
