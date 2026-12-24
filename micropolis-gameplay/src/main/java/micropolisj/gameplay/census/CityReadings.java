package micropolisj.gameplay.census;

import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.statistics.HistoryView;
import micropolisj.gameplay.view.PowerSupply;

/** What the {@link Advisor} reads about the city, now and in the past. */
public record CityReadings(
    CensusView census, PowerSupply power, HistoryView history, OverlayView landValueDecline) {}
