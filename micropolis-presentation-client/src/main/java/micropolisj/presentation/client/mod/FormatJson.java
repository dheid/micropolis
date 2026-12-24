package micropolisj.presentation.client.mod;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;

/** The one member of a manifest that every version of the format has. */
@JsonIgnoreProperties(ignoreUnknown = true)
record FormatJson(@Nullable Located<Integer> formatVersion) {}
