package micropolisj.presentation.client.mod;

import com.google.common.base.Ascii;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/** Collects what is wrong with one manifest. */
final class ManifestProblems {

  /** The longest text a message quotes, because the file may hold any. */
  static final int MAX_QUOTE_LENGTH = 200;

  private final List<ModProblem> problems = new ArrayList<>();

  void addError(int line, String messageKey, String... arguments) {
    problems.add(ModProblem.error(ModManifest.FILE_NAME, line, messageKey, shortened(arguments)));
  }

  private void addWarning(int line, String messageKey, String... arguments) {
    problems.add(ModProblem.warning(ModManifest.FILE_NAME, line, messageKey, shortened(arguments)));
  }

  /** Unknown members are no error, so that mods for a newer game still load. */
  void addUnknown(@Nullable Map<String, UnknownMember> members) {
    if (members != null) {
      members.forEach(
          (name, member) -> addWarning(member.line(), "mod.problem.unknown_member", name));
    }
  }

  boolean hasErrors() {
    return problems.stream().anyMatch(ModProblem::isError);
  }

  List<ModProblem> toList() {
    return ImmutableList.copyOf(problems);
  }

  private static String[] shortened(String... arguments) {
    return Stream.of(arguments)
        .map(argument -> Ascii.truncate(argument, MAX_QUOTE_LENGTH, "…"))
        .toArray(String[]::new);
  }
}
