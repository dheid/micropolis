package micropolisj.presentation.client.score.online;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The values that a page of a list reaches over.
 *
 * @param first the value of its best entry
 * @param last the value of its last entry
 */
public record PageRange(
    @JsonProperty(required = true) int first, @JsonProperty(required = true) int last) {}
