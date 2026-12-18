package micropolisj.presentation.client.demand;

/** A bar of the gauge in pixels of the picture of the gauge. */
public record DemandBar(DemandZone zone, int left, int top, int width, int height) {}
