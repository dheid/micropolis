package micropolisj.presentation.client.persistence;

/**
 * What is kept about city files besides their content.
 *
 * @param recent the list of recently played cities
 * @param timelines the earlier moments of each city
 */
public record CityMemories(RecentCityRecorder recent, TimelineStore timelines) {}
