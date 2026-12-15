package micropolisj.presentation.playtest.check;

import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.Setter;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.jspecify.annotations.Nullable;

/** The findings of a session, each defect once. */
public final class Findings {

  /** A city in ruins would fill the report with findings that all have one cause. */
  private static final int MAX_FINDINGS = 100;

  private static final int FINGERPRINT_CHARS = 16;

  /** By fingerprint, in the order of their first appearance. */
  private final Map<String, Finding> found = new LinkedHashMap<>();

  private final List<String> unreported = new ArrayList<>();

  /** Takes the picture of a new finding, while the city still shows it. */
  @Setter private Function<Finding, @Nullable String> camera = finding -> null;

  /** Keeps the city as it was before a new finding. */
  @Setter private Function<Finding, @Nullable String> evidence = finding -> null;

  public void report(Observation seen, int week) {
    report(seen, week, null);
  }

  public void report(Observation seen, int week, @Nullable String trace) {
    String fingerprint = fingerprint(seen);
    Finding known = found.get(fingerprint);
    if (known != null) {
      found.put(fingerprint, known.again());
    } else if (found.size() < MAX_FINDINGS) {
      found.put(
          fingerprint,
          new Finding(
              "F" + (found.size() + 1),
              seen.check(),
              seen.kind(),
              seen.check().severity(),
              week,
              seen.x(),
              seen.y(),
              1,
              fingerprint,
              Protocol.limit(seen.detail()),
              trace,
              null,
              null));
      unreported.add(fingerprint);
      Finding added = found.get(fingerprint);
      found.put(fingerprint, added.withFiles(camera.apply(added), evidence.apply(added)));
    }
  }

  /** The findings that appeared since the last call. */
  public List<Finding> drainNew() {
    List<Finding> fresh = unreported.stream().map(found::get).toList();
    unreported.clear();
    return fresh;
  }

  public List<Finding> all() {
    return List.copyOf(found.values());
  }

  /** Whether there is more than anomalies, which a slow machine can cause as well. */
  public boolean hasDefect() {
    return found.values().stream().anyMatch(finding -> finding.severity() != Severity.ANOMALY);
  }

  /** Depends only on the defect itself, not on the run that saw it. */
  private static String fingerprint(Observation seen) {
    String identity = String.join("|", seen.check().name(), seen.kind(), seen.place());
    return Hashing.sha256()
        .hashString(identity, StandardCharsets.UTF_8)
        .toString()
        .substring(0, FINGERPRINT_CHARS);
  }
}
