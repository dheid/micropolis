package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.online.StatusState;
import org.jspecify.annotations.Nullable;

/**
 * What became of a run, kept so that the game can ask for it.
 *
 * @param day the day it was decided, from which the note is kept for some time
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
record StatusNote(
    @JsonProperty(required = true) String id,
    @JsonProperty(required = true) StatusState state,
    @Nullable RefusalReason reason,
    @JsonProperty(required = true) LocalDate day) {

  /**
   * How many ids that were never held are noted as removed, as anyone can ask to remove any id. An
   * id of which something was held is noted beyond that.
   */
  static final int MAX_REMOVED_NOTES = 5_000;

  /** Whether another id that was never held may be noted as removed, if a request is usable. */
  static boolean hasRoomForUnheld(Collection<StatusNote> notes, List<RemovalRequest> requests) {
    return !requests.isEmpty()
        && notes.stream().filter(note -> note.state == StatusState.REMOVED).count()
            < MAX_REMOVED_NOTES;
  }

  StatusNote {
    checkArgument(SubmissionFolder.ID.matcher(id).matches(), "id");
    checkNotNull(state);
    checkNotNull(day);
  }
}
