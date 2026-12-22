package micropolisj.presentation.client.graph;

import micropolisj.gameplay.statistics.ChronicleEvent;

/**
 * A moment of the chronicle on the time axis.
 *
 * @param event what happened
 * @param cityTime the city time in weeks when it happened
 * @param position the share of the width of the plot, 0 at the oldest end and 1 at the newest
 */
public record GraphMoment(ChronicleEvent event, int cityTime, double position) {}
