package micropolisj.presentation.client.mod;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/** Checks the lists of a manifest and the ids of the mods they name. */
@RequiredArgsConstructor
final class ListChecks {

  private final ManifestProblems problems;
  private final TextChecks texts;

  List<String> authors(@Nullable Located<List<Located<String>>> authors, int ownerLine) {
    String member = "authors";
    if (authors == null || authors.value().isEmpty()) {
      texts.reportMissing(member, authors == null ? ownerLine : authors.line());
      return ImmutableList.of();
    }
    ImmutableList.Builder<String> names = ImmutableList.builder();
    for (Located<String> author : limited(member, authors)) {
      names.add(texts.required(member, author, author.line()).value());
    }
    return names.build();
  }

  List<ModRelation> relations(
      String member, @Nullable Located<List<Located<RelationJson>>> relations) {
    ImmutableList.Builder<ModRelation> checked = ImmutableList.builder();
    int index = 0;
    for (Located<RelationJson> relation : limited(member, relations)) {
      relation(member + "[" + index + "].", relation).ifPresent(checked::add);
      index++;
    }
    return checked.build();
  }

  private Optional<ModRelation> relation(String prefix, Located<RelationJson> relation) {
    RelationJson json = relation.value();
    problems.addUnknown(json.unknown());
    String versions = texts.optional(prefix + "version", json.version(), ModManifest.ANY_VERSION);
    return modId(prefix + "id", json.id(), relation.line())
        .map(id -> new ModRelation(id, versions));
  }

  List<ModId> modIds(String member, @Nullable Located<List<Located<String>>> ids) {
    return limited(member, ids).stream()
        .flatMap(id -> modId(member, id, id.line()).stream())
        .collect(ImmutableList.toImmutableList());
  }

  Optional<ModId> modId(String member, @Nullable Located<String> text, int ownerLine) {
    Located<String> id = texts.required(member, text, ownerLine);
    Optional<ModId> parsed = ModId.parse(id.value());
    if (parsed.isEmpty() && !id.value().isEmpty()) {
      problems.addError(id.line(), "mod.problem.id", id.value());
    }
    return parsed;
  }

  private <T> List<T> limited(String member, @Nullable Located<List<T>> list) {
    if (list == null) {
      return ImmutableList.of();
    }
    if (list.value().size() > ModLimits.MAX_LIST_ENTRIES) {
      problems.addError(
          list.line(),
          "mod.problem.too_many",
          member,
          Integer.toString(ModLimits.MAX_LIST_ENTRIES));
      return ImmutableList.of();
    }
    return list.value();
  }
}
