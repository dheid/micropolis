package micropolisj.presentation.client.query;

/**
 * One cause a query names together with what the player can do about it.
 *
 * @param cause what is behind the levels, for example "No power reaches this zone."
 * @param action what the player can do, for example "Connect it to a power plant."
 */
public record ZoneExplanation(String cause, String action) {}
