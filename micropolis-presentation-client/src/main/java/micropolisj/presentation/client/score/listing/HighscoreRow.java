package micropolisj.presentation.client.score.listing;

/**
 * A result as the list shows it.
 *
 * @param rank its place, which equal values share
 * @param value the points without their unit, or the time of a race
 * @param city the name of the city
 * @param date the day it was reached
 * @param thisCity whether the city being played reached it
 * @param spoken the row as one sentence for a screen reader
 */
public record HighscoreRow(
    String rank,
    String value,
    String city,
    String date,
    boolean thisCity,
    String online,
    String spoken) {}
