package micropolisj.presentation.playtest.verify;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.online.StatusState;
import org.jspecify.annotations.Nullable;

/**
 * Applies the submissions, verdicts and requests for removal of one run to the entries and tells
 * which of them are finished. A damaged one of them never ends the run.
 */
final class Intake {

  private static final Logger LOG = System.getLogger(Intake.class.getName());

  /** How long what became of a run can be asked for. */
  private static final int STATUS_DAYS = 30;

  private final Map<String, ListedEntry> entryById = new LinkedHashMap<>();

  private final Map<String, StatusNote> statusById = new LinkedHashMap<>();

  private final Set<String> finished = new TreeSet<>();

  /** The board and record of each entry, also of one that is removed in this run. */
  private final Set<List<String>> listedRuns = new HashSet<>();

  /** The keys of the runs that came in without an entry of their id. */
  private final Map<String, String> keys = new HashMap<>();

  /** The runs that have no verdict yet. */
  private final Set<String> waiting = new HashSet<>();

  private final LocalDate today;

  Intake(CheckerState state, LocalDate today) {
    this.today = today;
    state.entries().forEach(entry -> entryById.put(entry.id(), entry));
    state.entries().forEach(entry -> listedRuns.add(entry.runAndBoard()));
    state.statuses().stream()
        .filter(note -> today.isBefore(note.day().plusDays(STATUS_DAYS)))
        .forEach(note -> statusById.put(note.id(), note));
  }

  /**
   * Takes in what waits: first the submissions, then the requests for removal, so that a run and
   * its removal in one go leave nothing.
   *
   * @throws IOException if a folder cannot be read
   */
  void take(Arrivals arrivals) throws IOException {
    for (String id : arrivals.runs()) {
      takeRun(id, arrivals);
    }
    arrivals.removals().forEach(this::remove);
  }

  /** The new entries and statuses; what is on the server is not decided here. */
  List<ListedEntry> entries() {
    return List.copyOf(entryById.values());
  }

  List<StatusNote> statuses() {
    return List.copyOf(statusById.values());
  }

  /** The ids whose submission or request is finished. */
  List<String> done() {
    return List.copyOf(finished);
  }

  private void takeRun(String id, Arrivals arrivals) {
    Optional<SubmittedRun> run = arrivals.run(id);
    if (entryById.containsKey(id)) {
      // ids are public, so another run must not touch a listed one or what is told about it
      finished.add(id);
    } else if (run.isEmpty()) {
      takeUnreadable(id, arrivals);
    } else {
      keys.put(id, run.get().key());
      arrivals
          .verdict(id)
          .ifPresentOrElse(found -> settle(run.get(), found), () -> waiting.add(id));
    }
  }

  private void takeUnreadable(String id, Arrivals arrivals) {
    UnreadRun run = arrivals.unread(id);
    run.key().ifPresent(key -> keys.put(id, key));
    RefusalReason reason = run.refusal(id);
    if (reason == null) {
      waiting.add(id);
    } else {
      note(id, StatusState.REFUSED, reason);
    }
  }

  private void settle(SubmittedRun run, Verdict verdict) {
    RefusalReason reason = verdict.reason();
    if (reason != null) {
      note(run.id(), StatusState.REFUSED, reason);
    } else if (run.isTooLate()) {
      note(run.id(), StatusState.REFUSED, RefusalReason.CLOSED);
    } else {
      Integer value = verdict.value();
      if (value != null) {
        list(ListedEntry.listed(run, value, verdict.facts()));
      }
    }
  }

  private void list(ListedEntry entry) {
    if (listedRuns.add(entry.runAndBoard())) {
      entryById.put(entry.id(), entry);
      note(entry.id(), StatusState.LISTED, /* reason= */ null);
    } else {
      note(entry.id(), StatusState.REFUSED, RefusalReason.DUPLICATE);
    }
  }

  private void note(String id, StatusState state, @Nullable RefusalReason reason) {
    finished.add(id);
    StatusNote old = statusById.get(id);
    if (old == null || old.state() != state || old.reason() != reason) {
      statusById.put(id, new StatusNote(id, state, reason, today));
    }
  }

  /**
   * Removes what is known of an id if one of its requests has the key of the entry or, without an
   * entry, of the run that just came in. The requests are finished, except that a wrong one must
   * not finish a run that still waits for its verdict. The status then says that the run is
   * removed, which alone lets the game forget its deletion key; it says so too of an id of which
   * nothing is held, as far as the limit allows.
   */
  private void remove(String id, List<RemovalRequest> requests) {
    ListedEntry entry = entryById.get(id);
    String key = entry == null ? keys.get(id) : entry.key();
    boolean fits = key != null && requests.stream().anyMatch(request -> request.fits(key));
    if (fits) {
      entryById.remove(id);
      LOG.log(Level.INFO, id + ": removed");
    }
    if (fits
        || (key == null
            && !waiting.contains(id)
            && StatusNote.hasRoomForUnheld(statusById.values(), requests))) {
      note(id, StatusState.REMOVED, /* reason= */ null);
    }
    if (fits || !waiting.contains(id)) {
      finished.add(id);
    }
  }
}
