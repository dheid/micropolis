package micropolisj.gameplay.scenario;

/**
 * The numbers a {@link ScenarioGoal} is judged by, as they stand at the deadline of a scenario.
 *
 * @param cityClass the size class of the city, 0 (village) to 5 (megalopolis)
 * @param cityScore the rating of the city, 0 to 1000
 * @param trafficAverage the average traffic density
 * @param crimeAverage the average crime rate
 */
public record CityStanding(int cityClass, int cityScore, int trafficAverage, int crimeAverage) {}
