package micropolisj.presentation.client.mod;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** An entry of {@code dependencies} or {@code conflicts} as the file has it, unchecked. */
record RelationJson(
    @Nullable Located<String> id,
    @Nullable Located<String> version,
    @JsonAnySetter @Nullable Map<String, UnknownMember> unknown) {}
