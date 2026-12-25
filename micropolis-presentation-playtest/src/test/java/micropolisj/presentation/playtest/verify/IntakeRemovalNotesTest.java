package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.SECRET;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import micropolisj.presentation.client.score.online.StatusState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Anyone can ask to remove any id, so what is noted of ids that were never held is limited. */
class IntakeRemovalNotesTest {

  private static final LocalDate TODAY = LocalDate.of(2027, 1, 5);

  @TempDir private Path directory;

  @Test
  void notesNoMoreUnheldRunsThanItsLimit() throws IOException {
    List<StatusNote> notes =
        IntStream.range(0, StatusNote.MAX_REMOVED_NOTES)
            .mapToObj(number -> new StatusNote(idOf(number + 2), StatusState.REMOVED, null, TODAY))
            .toList();
    Checker checker = new Checker(directory);
    checker.remove(idOf(1), SECRET);
    Intake intake = new Intake(new CheckerState(List.of(), notes, Map.of()), TODAY);

    SubmissionFolder folder = new SubmissionFolder(directory.resolve("arrivals"));
    intake.take(new Arrivals(folder, folder));

    assertThat(intake.statuses()).hasSize(StatusNote.MAX_REMOVED_NOTES);
  }
}
