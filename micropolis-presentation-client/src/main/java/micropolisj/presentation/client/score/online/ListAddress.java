package micropolisj.presentation.client.score.online;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;

/** The path that the content of a list names as its own; the rest is read by whoever wants it. */
@JsonIgnoreProperties(ignoreUnknown = true)
record ListAddress(@Nullable String path) {}
