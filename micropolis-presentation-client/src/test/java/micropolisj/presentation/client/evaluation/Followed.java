package micropolisj.presentation.client.evaluation;

import micropolisj.testing.ReleaseProbe;

/** The values that followed a city and the probe on that city. */
record Followed(YearlyValues values, ReleaseProbe map) {}
