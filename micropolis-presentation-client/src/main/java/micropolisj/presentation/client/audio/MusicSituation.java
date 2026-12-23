package micropolisj.presentation.client.audio;

import micropolisj.presentation.client.maplook.light.DayPhase;

/**
 * What the choice of a piece looks at: the class of the city, from 0 (village), whether anyone
 * lives there, and the time of day that the map shows.
 */
record MusicSituation(int cityClass, boolean inhabited, DayPhase phase) {}
