package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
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

  StatusNote {
    checkArgument(SubmissionFolder.ID.matcher(id).matches(), "id");
    checkNotNull(state);
    checkNotNull(day);
  }
}
