package micropolisj.presentation.client.score.sharing;

/**
 * Something that leaves the computer when a result is published.
 *
 * @param field the component of the parcel that holds it
 * @param label what it is
 * @param value what it is in words
 */
public record ShownField(String field, String label, String value) {}
