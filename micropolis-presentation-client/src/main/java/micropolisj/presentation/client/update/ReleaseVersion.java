package micropolisj.presentation.client.update;

import com.google.common.base.Splitter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The numbers of a version such as {@code v2.10.0}, compared number by number, so that 2.10.0 is
 * newer than 2.9.0. Missing trailing parts count as zero; a suffix such as {@code -SNAPSHOT} is
 * ignored.
 */
public record ReleaseVersion(List<Integer> parts) implements Comparable<ReleaseVersion> {

  private static final Pattern FORMAT =
      Pattern.compile("[vV]?(\\d{1,6}(?:\\.\\d{1,6}){0,3})(?:[-+][0-9A-Za-z.+-]{0,40})?");

  public ReleaseVersion {
    List<Integer> normalized = new ArrayList<>(parts);
    while (!normalized.isEmpty() && normalized.getLast() == 0) {
      normalized.removeLast();
    }
    parts = List.copyOf(normalized);
  }

  /** The version the text names, or nothing if it does not start with numbers. */
  public static Optional<ReleaseVersion> parse(String text) {
    Matcher matcher = FORMAT.matcher(text.strip());
    if (!matcher.matches()) {
      return Optional.empty();
    }
    List<Integer> numbers = new ArrayList<>();
    for (String number : Splitter.on('.').split(matcher.group(1))) {
      numbers.add(Integer.parseInt(number));
    }
    return Optional.of(new ReleaseVersion(numbers));
  }

  @Override
  public int compareTo(ReleaseVersion other) {
    int length = Math.max(parts.size(), other.parts.size());
    for (int index = 0; index < length; index++) {
      int order = Integer.compare(partAt(index), other.partAt(index));
      if (order != 0) {
        return order;
      }
    }
    return 0;
  }

  private int partAt(int index) {
    return index < parts.size() ? parts.get(index) : 0;
  }
}
