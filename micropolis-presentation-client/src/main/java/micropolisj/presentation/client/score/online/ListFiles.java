package micropolisj.presentation.client.score.online;

import com.google.common.collect.Comparators;
import java.security.PublicKey;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.ScoreCategory;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reads the files of a list, which count only signed and with every member as it can be: one wrong
 * member makes the whole file damaged. Members that only a newer checker knows are left out.
 */
public final class ListFiles {

  private static final int PAGE_SIZE = 100;

  /** The values at 0, 1, … 100 % of a list. */
  private static final int PERCENTILES = 101;

  private static final Pattern ID =
      Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

  private static final Pattern VERSION = Pattern.compile("[0-9]{1,4}(\\.[0-9]{1,4}){2}");

  private static final Pattern COUNTRY_CODE = Pattern.compile("[A-Z]{2}");

  private static final Set<String> COUNTRIES = Set.of(Locale.getISOCountries());

  private static final JsonMapper STRICT =
      JsonMapper.builder()
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
          .build();

  private final List<PublicKey> keys;

  public ListFiles(Collection<PublicKey> keys) {
    this.keys = List.copyOf(keys);
  }

  /** The summary of a list, empty for anything else than a sound one that names the path. */
  public Optional<ListSummary> summary(byte[] file, String path, ScoreCategory category) {
    return read(file, path, ListSummary.class, summary -> isSound(summary, category));
  }

  /** The page with that number, from 1, of a list. */
  public Optional<ListPage> page(byte[] file, String path, ScoreCategory category, int number) {
    return read(file, path, ListPage.class, page -> isSound(page, category, number))
        .map(ListFiles::withKnownCountries);
  }

  /**
   * The page without the countries that this Java does not know. The server takes any two capital
   * letters, so one of them must not damage the page of everybody else.
   */
  private static ListPage withKnownCountries(ListPage page) {
    return new ListPage(
        page.path(),
        page.updated(),
        page.entries().stream().map(ListFiles::withKnownCountry).toList());
  }

  private static ListRow withKnownCountry(ListRow row) {
    String country = row.country();
    if (country == null || COUNTRIES.contains(country)) {
      return row;
    }
    return new ListRow(
        row.rank(),
        row.id(),
        row.name(),
        row.value(),
        row.day(),
        row.platform(),
        /* country= */ null,
        row.version(),
        row.facts());
  }

  private <T extends ListContent> Optional<T> read(
      byte[] file, String path, Class<T> type, Predicate<T> sound) {
    return ListSignature.open(file, path, keys)
        .flatMap(content -> {
          try {
            T read = STRICT.readValue(content, type);
            return Optional.ofNullable(read).filter(sound);
          } catch (JacksonException e) {
            return Optional.empty();
          }
        });
  }

  private static boolean isSound(ListSummary summary, ScoreCategory category) {
    int count = summary.count();
    List<PageRange> pages = summary.pages();
    return summary.updated() != null
        && count >= 0
        && summary.percentiles().size() == (count == 0 ? 0 : PERCENTILES)
        && pages.size() == Math.ceilDiv(count, PAGE_SIZE)
        && areValues(summary.percentiles(), category)
        && areValues(
            pages.stream().flatMap(page -> Stream.of(page.first(), page.last())).toList(),
            category);
  }

  private static boolean isSound(ListPage page, ScoreCategory category, int number) {
    List<ListRow> rows = page.entries();
    int before = (number - 1) * PAGE_SIZE;
    return page.updated() != null
        && !rows.isEmpty()
        && rows.size() <= PAGE_SIZE
        && IntStream.range(0, rows.size())
            .allMatch(index -> rows.get(index).rank() == before + index + 1)
        && areValues(rows.stream().map(ListRow::value).toList(), category)
        && rows.stream().allMatch(ListFiles::isSound);
  }

  private static boolean isSound(ListRow row) {
    String country = row.country();
    return row.id() != null
        && ID.matcher(row.id()).matches()
        && row.name() != null
        && row.day() != null
        && row.platform() != null
        && (country == null || COUNTRY_CODE.matcher(country).matches())
        && row.version() != null
        && VERSION.matcher(row.version()).matches();
  }

  /** Whether these are values of a list: none negative and the best first. */
  private static boolean areValues(List<Integer> values, ScoreCategory category) {
    return values.stream().allMatch(value -> value >= 0)
        && Comparators.isInOrder(values, category::compare);
  }
}
