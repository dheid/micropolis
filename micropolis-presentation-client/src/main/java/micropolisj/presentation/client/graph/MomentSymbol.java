package micropolisj.presentation.client.graph;

/**
 * A symbol above the plot.
 *
 * @param sort the sort it shows
 * @param x the place of its middle in pixels
 */
public record MomentSymbol(MomentSort sort, double x) {}
