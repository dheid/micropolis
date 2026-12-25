package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.SubmissionFolder.REMOVAL;
import static micropolisj.presentation.playtest.verify.SubmissionFolder.SUBMITTED_RUN;
import static micropolisj.presentation.playtest.verify.SubmissionFolder.VERDICT;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import tools.jackson.core.JacksonException;

/**
 * What waits to be taken into the lists: submissions and requests for removal in one folder and the
 * verdicts in another one or the same. A damaged file is logged and never ends the run.
 */
@RequiredArgsConstructor
final class Arrivals {

  private static final Logger LOG = System.getLogger(Arrivals.class.getName());

  private final SubmissionFolder submissions;

  private final SubmissionFolder verdicts;

  /**
   * The ids of the submissions, in the order of the ids.
   *
   * @throws IOException if the folder cannot be read
   */
  List<String> runs() throws IOException {
    return submissions.ids(SUBMITTED_RUN);
  }

  /** The submission of an id; empty if it is damaged. */
  Optional<SubmittedRun> run(String id) {
    Optional<byte[]> file = submissions.read(id, SUBMITTED_RUN, SubmittedRun.MAX_BYTES);
    try {
      return file.map(json -> SubmittedRun.parse(id, json));
    } catch (JacksonException | IllegalArgumentException e) {
      LOG.log(Level.WARNING, id + ": damaged submission");
      return Optional.empty();
    }
  }

  /** What can still be said of a submission that is no usable {@link SubmittedRun}. */
  UnreadRun unread(String id) {
    Optional<byte[]> file = submissions.read(id, SUBMITTED_RUN, SubmittedRun.MAX_BYTES);
    Optional<SubmissionHead> head;
    try {
      head = file.map(SubmissionHead::parse);
    } catch (JacksonException | IllegalArgumentException e) {
      head = Optional.empty();
    }
    return new UnreadRun(head, verdict(id));
  }

  /** The verdict of a run; empty if there is no usable one, so that the run is checked again. */
  Optional<Verdict> verdict(String id) {
    Optional<byte[]> file = verdicts.read(id, VERDICT, Verdict.MAX_BYTES);
    try {
      return file.filter(json -> json.length <= Verdict.MAX_BYTES).map(Verdict::parse);
    } catch (JacksonException | IllegalArgumentException e) {
      LOG.log(Level.WARNING, id + ": damaged verdict, the run is checked again");
      return Optional.empty();
    }
  }

  /**
   * The usable requests for removal by the id they name; several can name one, with other secrets.
   * An id of which every request is damaged has an empty list.
   *
   * @throws IOException if the folder cannot be read
   */
  Map<String, List<RemovalRequest>> removals() throws IOException {
    Map<String, List<RemovalRequest>> requests = new LinkedHashMap<>();
    for (String name : submissions.removalNames()) {
      String id = name.substring(0, name.indexOf('.'));
      read(id, name)
          .ifPresentOrElse(
              request -> listOf(requests, id).add(request), () -> listOf(requests, id));
    }
    return requests;
  }

  private Optional<RemovalRequest> read(String id, String name) {
    Optional<byte[]> file = submissions.read(name, REMOVAL, RemovalRequest.MAX_BYTES);
    try {
      return file.map(json -> RemovalRequest.parse(id, json));
    } catch (JacksonException | IllegalArgumentException e) {
      LOG.log(Level.WARNING, id + ": damaged request for removal");
      return Optional.empty();
    }
  }

  private static List<RemovalRequest> listOf(
      Map<String, List<RemovalRequest>> requests, String id) {
    return requests.computeIfAbsent(id, key -> new ArrayList<>());
  }
}
