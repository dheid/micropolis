package micropolisj.presentation.client.ambience;

import micropolisj.foundation.map.CityLocation;

/**
 * A tile of road that a car passes.
 *
 * @param across whether the road runs from left to right, so that the car moves between the ears
 */
record PassingRoad(CityLocation place, boolean across) {}
