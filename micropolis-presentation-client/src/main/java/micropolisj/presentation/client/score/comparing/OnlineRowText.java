package micropolisj.presentation.client.score.comparing;

/**
 * A row of an online list in words.
 *
 * @param gap whether rows are left out here; such a row has only {@code spoken}
 * @param rank the place, empty for a result that is not in the list
 * @param value the points or the time
 * @param name the public name, or "You"
 * @param country the name of the country, empty for none
 * @param date the day of the result
 * @param own whether it is the result of the player
 * @param spoken the row as one sentence for a screen reader
 */
public record OnlineRowText(
    boolean gap,
    String rank,
    String value,
    String name,
    String country,
    String date,
    boolean own,
    String spoken) {}
