package micropolisj.gameplay.goal;

/**
 * The numbers of a city at a yearly evaluation, by which its goals are judged.
 *
 * @param population the people who live in the city
 * @param poweredZones the zones that have power
 * @param unpoweredZones the zones that have none
 * @param cashFlow what the city earned in the year less what it spent
 * @param funds the money of the city after the settlement of the year
 * @param debt what the city owes on its loan
 */
public record CityYear(
    int population, int poweredZones, int unpoweredZones, int cashFlow, int funds, int debt) {}
