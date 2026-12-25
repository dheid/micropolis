package micropolisj.presentation.client.evaluation;

/** A measure the player may choose, and whether it is chosen. */
public record MeasureChoice(CityMeasure measure, boolean chosen) {}
