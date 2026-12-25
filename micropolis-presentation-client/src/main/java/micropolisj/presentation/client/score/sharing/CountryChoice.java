package micropolisj.presentation.client.score.sharing;

/**
 * A country the player can show.
 *
 * @param code the ISO 3166 code, empty for none
 * @param name the name in the language of the game
 */
public record CountryChoice(String code, String name) {}
