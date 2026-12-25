package micropolisj.presentation.client.evaluation;

/** A measure as the latest evaluation found it, and how it moved since the one a year before. */
public record MeasureStanding(CityMeasure measure, int value, Trend trend) {}
