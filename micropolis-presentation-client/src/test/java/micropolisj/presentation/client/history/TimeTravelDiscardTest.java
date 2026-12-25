package micropolisj.presentation.client.history;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TimeTravelDiscardTest {

  private static final int FRAMES_PER_YEAR = 48 * 16 * 2;

  private final City city = new City(new Random(1));
  private final PlayedHistory history = new PlayedHistory(() -> city, () -> true, move -> {});
  private final UnsavedChanges changes = new UnsavedChanges();
  private final Answers answers = new Answers();
  private final List<TimeTravelView> views = new ArrayList<>();
  private final TimeTravelRestore restore =
      new TimeTravelRestore(
          history, new SameCityHost(city), this::answer, answers, new ImmediatePause(), changes);
  private Optional<TimeTravelChoice> choice = Optional.empty();

  /** Gives the answer once and closes the list the next time, as a player does. */
  private CompletionStage<Optional<TimeTravelChoice>> answer(TimeTravelView view) {
    views.add(view);
    Optional<TimeTravelChoice> given = choice;
    choice = Optional.empty();
    return completedStage(given);
  }

  /** Leaves two branches: the one left, listed first, and the one played on. */
  @BeforeEach
  void goBackAYear() {
    for (int i = 0; i < 2 * FRAMES_PER_YEAR; i++) {
      city.getSimulation().step().animate();
      history.stepped();
    }
    choice = Optional.of(new TimeTravelChoice(1, /* discards= */ false));
    restore.choose();
    views.clear();
    changes.saved();
  }

  private void discardTheLeftBranch() {
    choice = Optional.of(new TimeTravelChoice(0, /* discards= */ true));
    restore.choose();
  }

  @Test
  void forgetsTheDiscardedBranch() {
    discardTheLeftBranch();

    assertThat(history.travel().getTimeline().branches()).hasSize(1);
  }

  @Test
  void showsTheMomentsAgainAfterDiscarding() {
    discardTheLeftBranch();

    assertThat(views).hasSize(2);
  }

  @Test
  void keepsTheBranchWhenTheMayorDeclines() {
    answers.setConfirmed(false);

    discardTheLeftBranch();

    assertThat(history.travel().getTimeline().branches()).hasSize(2);
  }

  @Test
  void countsAsAChangeToSave() {
    discardTheLeftBranch();

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void offersToDiscardOnlyBranchesThatAreNotPlayed() {
    restore.choose();

    TimeTravelView view = views.getFirst();
    assertThat(view.entries().stream().filter(view::canDiscard))
        .isNotEmpty()
        .allSatisfy(entry -> assertThat(entry.branch().number()).isZero());
  }
}
