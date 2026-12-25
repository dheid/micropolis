package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Enums;
import java.time.LocalDate;
import java.util.List;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.presentation.client.score.BoardPath;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.score.online.Platform;
import org.jspecify.annotations.Nullable;

/**
 * An entry of the lists as the checker keeps it: the value and the facts of the replay and what the
 * player said about themselves. The moves are not kept, only their hash.
 *
 * @param key the SHA-256 of the deletion key
 * @param board the path of the board
 * @param group the SHA-256 of the group code
 * @param movesHash the SHA-256 of the record of the run, so that it is listed once on its board
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
record ListedEntry(
    @JsonProperty(required = true) String id,
    @JsonProperty(required = true) String key,
    @JsonProperty(required = true) String board,
    @JsonProperty(required = true) int value,
    @JsonProperty(required = true) ListedName name,
    @JsonProperty(required = true) LocalDate day,
    @JsonProperty(required = true) Platform platform,
    @Nullable String country,
    @Nullable String group,
    @JsonProperty(required = true) String version,
    @JsonProperty(required = true) String movesHash,
    @Nullable RunFacts facts) {

  ListedEntry {
    checkArgument(SubmissionFolder.ID.matcher(id).matches(), "id");
    checkArgument(BoardPath.read(board).isPresent(), "board");
    checkArgument(value >= 0, "value");
    checkNotNull(key);
    checkNotNull(name);
    checkNotNull(day);
    checkNotNull(platform);
    checkNotNull(version);
    checkNotNull(movesHash);
    facts = withoutFreeText(facts);
  }

  /**
   * The facts with no text but the names that the game knows, because a list is signed: no version,
   * and no problem that is none.
   */
  private static @Nullable RunFacts withoutFreeText(@Nullable RunFacts facts) {
    if (facts == null) {
      return null;
    }
    String problem = facts.worstProblem();
    return new RunFacts(
        facts.population(),
        facts.rating(),
        facts.approval(),
        facts.funds(),
        facts.debt(),
        facts.taxRate(),
        facts.disasters(),
        facts.disastersOn(),
        problem != null && Enums.getIfPresent(CityProblem.class, problem).isPresent()
            ? problem
            : null,
        facts.aids(),
        /* gameVersion= */ null);
  }

  static ListedEntry listed(SubmittedRun run, int value, @Nullable RunFacts facts) {
    return new ListedEntry(
        run.id(),
        run.key(),
        run.board(),
        value,
        run.publicName(),
        run.submittedOn(),
        run.platform(),
        run.country(),
        run.group(),
        run.game(),
        run.movesHash(),
        facts);
  }

  /** What no two entries share. */
  List<String> runAndBoard() {
    return List.of(board, movesHash);
  }

  ScoreBoard scoreBoard() {
    return BoardPath.read(board).orElseThrow();
  }
}
