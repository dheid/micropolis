package micropolisj.presentation.client.mod;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** The members of {@code mod.json} as the file has them, unchecked; absent ones are null. */
record ManifestJson(
    @Nullable Located<Integer> formatVersion,
    @Nullable Located<String> id,
    @Nullable Located<LocalizedText> name,
    @Nullable Located<String> version,
    @Nullable Located<List<Located<String>>> authors,
    @Nullable Located<String> license,
    @Nullable Located<LocalizedText> description,
    @Nullable Located<String> homepage,
    @Nullable Located<String> gameVersion,
    @Nullable Located<List<Located<RelationJson>>> dependencies,
    @Nullable Located<List<Located<RelationJson>>> conflicts,
    @Nullable Located<List<Located<String>>> loadAfter,
    @JsonAnySetter @Nullable Map<String, UnknownMember> unknown) {}
