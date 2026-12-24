package micropolisj.presentation.client.mod;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

/**
 * What came of reading something of a mod: the checked value, perhaps with warnings, or the
 * problems that prevent it.
 */
public final class ModReading<T> {

  private final @Nullable T value;

  /** Everything that was found, in the order of the reading. */
  @Getter private final List<ModProblem> problems;

  private ModReading(@Nullable T value, List<ModProblem> problems) {
    this.value = value;
    this.problems = ImmutableList.copyOf(problems);
  }

  static <T> ModReading<T> success(T value, List<ModProblem> warnings) {
    return new ModReading<>(value, warnings);
  }

  static <T> ModReading<T> failure(List<ModProblem> problems) {
    return new ModReading<>(null, problems);
  }

  /** The value, or nothing if one of the problems is an error. */
  public Optional<T> getValue() {
    return Optional.ofNullable(value);
  }
}
