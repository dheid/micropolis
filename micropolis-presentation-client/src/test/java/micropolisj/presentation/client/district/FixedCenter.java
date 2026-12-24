package micropolisj.presentation.client.district;

import micropolisj.foundation.view.CityCenter;

/** The city center of fake overlays, which the statistics never ask for. */
record FixedCenter(int getCenterX, int getCenterY) implements CityCenter {}
