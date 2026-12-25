package micropolisj.presentation.client.score;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.io.IOException;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * The content of the file. Further parts are added as further members that older files do not have,
 * so each one may be missing.
 *
 * @param version the version of the format; raised only if an older game must not read the file
 * @param entries the results of the player
 * @param challenges the targets of accepted challenges, which {@link ChallengeDocument} reads, so
 *     that a damaged one costs no result
 * @param seenRuns how far the runs had come, which {@link SeenRunDocument} reads, for the same
 *     reason
 * @param submissions what was published, which {@link SubmissionDocument} reads one by one
 */
@JsonIgnoreProperties(
    value = {"challenges", "seenRuns", "submissions"},
    allowGetters = true)
record ScoreDocument(
    @Nullable Integer version,
    @Nullable List<ScoreEntry> entries,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) @Nullable List<ChallengeTarget> challenges,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) @Nullable List<SeenRun> seenRuns,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) @Nullable List<Submission> submissions) {

  /**
   * The entries, if a game that knows the formats up to the given version can read them.
   *
   * @throws IOException for a version that no such game has written
   */
  List<ScoreEntry> entriesUpTo(int known) throws IOException {
    if (version != null && (version < 1 || version > known)) {
      throw new IOException("Unknown version of the file: " + version);
    }
    return entries == null ? List.of() : entries;
  }
}
