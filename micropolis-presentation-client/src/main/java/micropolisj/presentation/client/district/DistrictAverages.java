package micropolisj.presentation.client.district;

/**
 * What a district is like: the averages over its tiles of the four overlays by which districts are
 * compared, each rounded down.
 *
 * @param district the number of the district, as in {@link Districts}
 * @param tiles how many tiles it has
 */
public record DistrictAverages(
    int district, int tiles, int populationDensity, int landValue, int crime, int pollution) {}
