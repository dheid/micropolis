package micropolisj.presentation.client.mod;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Turns the members of a manifest into a checked one and collects all problems on the way. */
final class ManifestCheck {

  /** The expression semver.org recommends for semantic versions. */
  private static final Pattern VERSION =
      Pattern.compile(
          "(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)"
              + "(?:-((?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)"
              + "(?:\\.(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?"
              + "(?:\\+([0-9a-zA-Z-]+(?:\\.[0-9a-zA-Z-]+)*))?");

  /** The characters of an SPDX license identifier; whether the license exists is not checked. */
  private static final Pattern LICENSE = Pattern.compile("[A-Za-z0-9][A-Za-z0-9.+-]*");

  private final ManifestProblems problems;
  private final TextChecks texts;
  private final ListChecks lists;

  ManifestCheck(ManifestProblems problems) {
    this.problems = problems;
    texts = new TextChecks(problems);
    lists = new ListChecks(problems, texts);
  }

  Optional<ModManifest> check(Located<ManifestJson> file) {
    int line = file.line();
    ManifestJson json = file.value();
    problems.addUnknown(json.unknown());
    if (json.formatVersion() == null) {
      texts.reportMissing("formatVersion", line);
    }
    Optional<ModId> id = lists.modId("id", json.id(), line);
    LocalizedText name = texts.localized("name", json.name(), line, ModLimits.MAX_LINE_LENGTH);
    String version =
        texts.matching(
            VERSION, texts.required("version", json.version(), line), "mod.problem.version");
    List<String> authors = lists.authors(json.authors(), line);
    String license =
        texts.matching(
            LICENSE, texts.required("license", json.license(), line), "mod.problem.license");
    LocalizedText description =
        texts.localized("description", json.description(), line, ModLimits.MAX_DESCRIPTION_LENGTH);
    String homepage = texts.optional("homepage", json.homepage(), "");
    String gameVersion = texts.optional("gameVersion", json.gameVersion(), ModManifest.ANY_VERSION);
    List<ModRelation> dependencies = lists.relations("dependencies", json.dependencies());
    List<ModRelation> conflicts = lists.relations("conflicts", json.conflicts());
    List<ModId> loadAfter = lists.modIds("loadAfter", json.loadAfter());
    if (problems.hasErrors()) {
      return Optional.empty();
    }
    return id.map(checkedId ->
        new ModManifest(
            ModManifest.FORMAT_VERSION,
            checkedId,
            name,
            version,
            authors,
            license,
            description,
            homepage,
            gameVersion,
            dependencies,
            conflicts,
            loadAfter));
  }
}
